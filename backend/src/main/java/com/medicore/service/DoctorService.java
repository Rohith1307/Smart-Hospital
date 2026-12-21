package com.medicore.service;

import com.medicore.dto.request.ConsultationNoteRequest;
import com.medicore.dto.request.PrescriptionRequest;
import com.medicore.dto.request.QueueStatusUpdateRequest;
import com.medicore.dto.response.*;
import com.medicore.entity.*;
import com.medicore.exception.BadRequestException;
import com.medicore.exception.ConflictException;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.repository.*;
import com.medicore.security.UserDetailsImpl;
import com.medicore.websocket.QueueWebSocketService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class DoctorService {
    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final ConsultationNoteRepository consultationNoteRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final TriageAssessmentRepository triageRepository;
    private final PatientQueueRepository queueRepository;
    private final NotificationRepository notificationRepository;
    private final AuditLogRepository auditLogRepository;
    private final QueueWebSocketService wsService;
    private final PatientService patientService;

    public DoctorService(UserRepository u, DoctorProfileRepository dp, ConsultationNoteRepository cn,
                         PrescriptionRepository pr, AppointmentRepository ar, TriageAssessmentRepository tr,
                         PatientQueueRepository qr, NotificationRepository nr, AuditLogRepository al,
                         QueueWebSocketService ws, PatientService ps) {
        this.userRepository=u; this.doctorProfileRepository=dp; this.consultationNoteRepository=cn;
        this.prescriptionRepository=pr; this.appointmentRepository=ar; this.triageRepository=tr;
        this.queueRepository=qr; this.notificationRepository=nr; this.auditLogRepository=al;
        this.wsService=ws; this.patientService=ps;
    }

    @Transactional(readOnly=true)
    public List<DoctorProfileResponse> getAllDoctors() {
        return doctorProfileRepository.findAll().stream()
                .filter(profile -> Boolean.TRUE.equals(profile.getAvailable())
                        && Boolean.TRUE.equals(profile.getUser().getEnabled()))
                .map(this::toDoctorResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly=true)
    public DoctorProfileResponse getDoctorById(Long doctorId) {
        DoctorProfile dp = doctorProfileRepository.findByUserId(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor","id",doctorId));
        return toDoctorResponse(dp);
    }

    @Transactional(readOnly=true)
    public DoctorProfileResponse getMyProfile(UserDetailsImpl me) {
        DoctorProfile dp = doctorProfileRepository.findByUserId(me.getId())
                .orElseThrow(() -> new ResourceNotFoundException("DoctorProfile","userId",me.getId()));
        return toDoctorResponse(dp);
    }

    @Transactional(readOnly = true)
    public PatientLookupResponse lookupPatient(String email) {
        if (email == null || email.isBlank()) throw new BadRequestException("Enter a patient email address");
        User patient = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "email", email));
        patientService.requirePatientAccount(patient);
        return new PatientLookupResponse(patient.getId(), patient.getFullName(), patient.getEmail());
    }

    @Transactional(readOnly = true)
    public List<PatientLookupResponse> searchPatients(String query) {
        String term = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (term.length() < 2) throw new BadRequestException("Enter at least two email characters");
        return userRepository.searchActivePatientsByEmail(Role.RoleName.ROLE_PATIENT, term, PageRequest.of(0, 10))
                .stream().map(patient -> new PatientLookupResponse(
                        patient.getId(), patient.getFullName(), patient.getEmail())).toList();
    }

    @Transactional(readOnly=true)
    public DashboardStatsResponse getDoctorDashboardStats(UserDetailsImpl me) {
        long critical = queueRepository.countByUrgencyLevel(TriageAssessment.UrgencyLevel.CRITICAL);
        long high = queueRepository.countByUrgencyLevel(TriageAssessment.UrgencyLevel.HIGH);
        long pending = queueRepository.countByStatus(PatientQueue.QueueStatus.WAITING);
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime todayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        long todayAppts = appointmentRepository.findByDoctorIdAndAppointmentDateTimeBetween(me.getId(),todayStart,todayEnd).size();
        long completed = appointmentRepository.countByDoctorIdAndStatus(me.getId(),Appointment.AppointmentStatus.COMPLETED);
        long unread = notificationRepository.countByUserIdAndIsReadFalse(me.getId());
        return DashboardStatsResponse.builder().todayAppointments(todayAppts).pendingAssessments(pending)
                .criticalPatients(critical).highPriorityPatients(high).completedConsultations(completed)
                .unreadNotifications(unread).build();
    }

    @Transactional(readOnly=true)
    public List<QueueResponse> getActiveQueue() {
        List<PatientQueue.QueueStatus> active = Arrays.asList(
                PatientQueue.QueueStatus.WAITING, PatientQueue.QueueStatus.CALLED, PatientQueue.QueueStatus.IN_PROGRESS);
        return queueRepository.findByStatusInOrderByPositionAsc(active)
                .stream().map(this::toQueueResponse).collect(Collectors.toList());
    }

    @Transactional
    public QueueResponse updateQueueStatus(Long queueId, QueueStatusUpdateRequest req, UserDetailsImpl doctor) {
        PatientQueue entry = queueRepository.findByIdForUpdate(queueId)
                .orElseThrow(() -> new ResourceNotFoundException("QueueEntry","id",queueId));
        PatientQueue.QueueStatus currentStatus = entry.getStatus();
        PatientQueue.QueueStatus nextStatus = req.getStatus();
        if (currentStatus == nextStatus && req.getAssignedDoctorId() == null && req.getClinicianNote() == null)
            return toQueueResponse(entry);
        if (currentStatus != nextStatus && !isAllowedQueueTransition(currentStatus, nextStatus))
            throw new ConflictException("This queue status change is not allowed");
        if (req.getAssignedDoctorId()!=null) {
            User d = userRepository.findById(req.getAssignedDoctorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor","id",req.getAssignedDoctorId()));
            DoctorProfile profile = doctorProfileRepository.findByUserId(d.getId())
                    .orElseThrow(() -> new BadRequestException("Select a valid doctor"));
            if (!Boolean.TRUE.equals(d.getEnabled()) || !Boolean.TRUE.equals(profile.getAvailable()))
                throw new BadRequestException("This doctor is not available for assignment");
            entry.setAssignedDoctor(d);
        }
        entry.setStatus(nextStatus);
        if (req.getClinicianNote()!=null) entry.setClinicianNote(req.getClinicianNote());
        switch (nextStatus) {
            case CALLED -> entry.setCalledAt(LocalDateTime.now());
            case IN_PROGRESS -> entry.setStartedAt(LocalDateTime.now());
            case COMPLETED, CANCELLED -> entry.setCompletedAt(LocalDateTime.now());
            default -> {}
        }
        queueRepository.save(entry);
        auditLogRepository.save(AuditLog.builder().user(userRepository.getReferenceById(doctor.getId()))
                .action("QUEUE_STATUS_UPDATE").resourceType("PatientQueue").resourceId(queueId)
                .details("Status → "+nextStatus).build());
        if (currentStatus != nextStatus) {
            User patient = entry.getTriageAssessment().getPatient();
            notificationRepository.save(Notification.builder().user(patient)
                    .title("Care Status Updated").message("Your care status is now " + nextStatus.name().toLowerCase().replace('_', ' ') + ".")
                    .resource("triage", entry.getTriageAssessment().getId())
                    .type(Notification.NotificationType.QUEUE_UPDATE).build());
            wsService.sendUserNotification(patient.getEmail());
        }
        wsService.broadcastQueueUpdate(getActiveQueue());
        return toQueueResponse(entry);
    }

    private boolean isAllowedQueueTransition(PatientQueue.QueueStatus current, PatientQueue.QueueStatus next) {
        return switch (current) {
            case WAITING -> next == PatientQueue.QueueStatus.CALLED || next == PatientQueue.QueueStatus.CANCELLED;
            case CALLED -> next == PatientQueue.QueueStatus.IN_PROGRESS || next == PatientQueue.QueueStatus.CANCELLED;
            case IN_PROGRESS -> next == PatientQueue.QueueStatus.COMPLETED || next == PatientQueue.QueueStatus.CANCELLED;
            case ON_HOLD -> next == PatientQueue.QueueStatus.WAITING;
            case COMPLETED, CANCELLED -> false;
        };
    }

    @Transactional
    public ConsultationNoteResponse addConsultationNote(ConsultationNoteRequest req, UserDetailsImpl doctor) {
        User patient = userRepository.findById(req.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient","id",req.getPatientId()));
        patientService.requirePatientAccount(patient);
        User docUser = userRepository.getReferenceById(doctor.getId());
        Appointment appt = null;
        if (req.getAppointmentId() != null) {
            appt = appointmentRepository.findById(req.getAppointmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", req.getAppointmentId()));
            if (!appt.getPatient().getId().equals(patient.getId())
                    || appt.getDoctor() == null || !appt.getDoctor().getId().equals(doctor.getId())) {
                throw new BadRequestException("Appointment does not belong to this patient and doctor");
            }
        }
        ConsultationNote note = ConsultationNote.builder().patient(patient).doctor(docUser).appointment(appt)
                .subjective(req.getSubjective()).objective(req.getObjective()).assessment(req.getAssessment())
                .plan(req.getPlan()).diagnosis(req.getDiagnosis()).followUpInstructions(req.getFollowUpInstructions())
                .isPrivate(req.getIsPrivate()!=null&&req.getIsPrivate()).build();
        consultationNoteRepository.save(note);
        auditLogRepository.save(AuditLog.builder().user(docUser).action("CONSULTATION_NOTE_CREATED")
                .resourceType("ConsultationNote").resourceId(note.getId()).details("Patient: "+patient.getFullName()).build());
        if (!Boolean.TRUE.equals(note.getIsPrivate())) {
            notificationRepository.save(Notification.builder().user(patient)
                    .title("Consultation Note Shared").message("Your care team shared a consultation note with you.")
                    .resource("consultation", note.getId())
                    .type(Notification.NotificationType.SYSTEM).build());
            wsService.sendUserNotification(patient.getEmail());
        }
        return toNoteResponse(note);
    }

    @Transactional(readOnly=true)
    public List<ConsultationNoteResponse> getPatientNotes(Long patientId, UserDetailsImpl doctor) {
        return consultationNoteRepository.findByPatientIdOrderByCreatedAtDesc(patientId)
                .stream().map(this::toNoteResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly=true)
    public List<ConsultationNoteResponse> getMyNotes(UserDetailsImpl doctor) {
        return consultationNoteRepository.findByDoctorIdAndHiddenFromDoctorAtIsNullOrderByCreatedAtDesc(doctor.getId())
                .stream().map(this::toNoteResponse).toList();
    }

    @Transactional
    public void hideNoteFromMyHistory(Long id, UserDetailsImpl doctor) {
        ConsultationNote note = consultationNoteRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("ConsultationNote", "id", id));
        if (!note.getDoctor().getId().equals(doctor.getId()))
            throw new org.springframework.security.access.AccessDeniedException("Only the author can remove this note from history");
        if (note.getHiddenFromDoctorAt() != null) return;
        note.setHiddenFromDoctorAt(LocalDateTime.now());
        consultationNoteRepository.save(note);
        auditLogRepository.save(AuditLog.builder().user(note.getDoctor()).action("CONSULTATION_HISTORY_REMOVE")
                .resourceType("ConsultationNote").resourceId(id).details("Removed from doctor's history").build());
    }

    @Transactional
    public int clearMyNoteHistory(UserDetailsImpl doctor) {
        int count = consultationNoteRepository.hideAllFromDoctor(doctor.getId(), LocalDateTime.now());
        if (count > 0) auditLogRepository.save(AuditLog.builder().user(userRepository.getReferenceById(doctor.getId()))
                .action("CONSULTATION_HISTORY_CLEAR").resourceType("ConsultationNote")
                .details("Removed " + count + " notes from doctor's history").build());
        return count;
    }

    @Transactional
    public PrescriptionResponse createPrescription(PrescriptionRequest req, UserDetailsImpl doctor) {
        User patient = userRepository.findById(req.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient","id",req.getPatientId()));
        patientService.requirePatientAccount(patient);
        User docUser = userRepository.getReferenceById(doctor.getId());
        Prescription rx = Prescription.builder().patient(patient).doctor(docUser)
                .medicationName(req.getMedicationName()).dosage(req.getDosage()).frequency(req.getFrequency())
                .duration(req.getDuration()).instructions(req.getInstructions())
                .prescribedDate(req.getPrescribedDate()).expiryDate(req.getExpiryDate()).notes(req.getNotes()).build();
        prescriptionRepository.save(rx);
        auditLogRepository.save(AuditLog.builder().user(docUser).action("PRESCRIPTION_CREATED")
                .resourceType("Prescription").resourceId(rx.getId())
                .details("Medication: "+req.getMedicationName()+" | Patient: "+patient.getFullName()).build());
        notificationRepository.save(Notification.builder().user(patient)
                .title("New Prescription").message("Your care team added a prescription to your records.")
                .resource("prescription", rx.getId())
                .type(Notification.NotificationType.SYSTEM).build());
        wsService.sendUserNotification(patient.getEmail());
        return toPrescriptionResponse(rx);
    }

    @Transactional(readOnly=true)
    public List<PrescriptionResponse> getPatientPrescriptions(Long patientId, UserDetailsImpl viewer) {
        patientService.requirePatientAccess(patientId, viewer);
        return prescriptionRepository.findByPatientIdOrderByCreatedAtDesc(patientId)
                .stream().map(this::toPrescriptionResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly=true)
    public List<PrescriptionResponse> getMyPrescriptions(UserDetailsImpl doctor) {
        return prescriptionRepository.findByDoctorIdAndHiddenFromDoctorAtIsNullOrderByCreatedAtDesc(doctor.getId())
                .stream().map(this::toPrescriptionResponse).toList();
    }

    @Transactional
    public void hidePrescriptionFromMyHistory(Long id, UserDetailsImpl doctor) {
        Prescription rx = prescriptionRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription", "id", id));
        if (!rx.getDoctor().getId().equals(doctor.getId()))
            throw new org.springframework.security.access.AccessDeniedException("Only the prescribing doctor can remove this prescription from history");
        if (rx.getHiddenFromDoctorAt() != null) return;
        rx.setHiddenFromDoctorAt(LocalDateTime.now());
        prescriptionRepository.save(rx);
        auditLogRepository.save(AuditLog.builder().user(rx.getDoctor()).action("PRESCRIPTION_HISTORY_REMOVE")
                .resourceType("Prescription").resourceId(id).details("Removed from doctor's history").build());
    }

    @Transactional
    public int clearMyPrescriptionHistory(UserDetailsImpl doctor) {
        int count = prescriptionRepository.hideAllFromDoctor(doctor.getId(), LocalDateTime.now());
        if (count > 0) auditLogRepository.save(AuditLog.builder().user(userRepository.getReferenceById(doctor.getId()))
                .action("PRESCRIPTION_HISTORY_CLEAR").resourceType("Prescription")
                .details("Removed " + count + " prescriptions from doctor's history").build());
        return count;
    }

    @Transactional
    public PrescriptionResponse updatePrescriptionStatus(Long id, Prescription.PrescriptionStatus status,
                                                         UserDetailsImpl doctor) {
        Prescription rx = prescriptionRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription", "id", id));
        if (!rx.getDoctor().getId().equals(doctor.getId()))
            throw new org.springframework.security.access.AccessDeniedException("Only the prescribing doctor can change this prescription");
        if (status != Prescription.PrescriptionStatus.ACTIVE && status != Prescription.PrescriptionStatus.CANCELLED)
            throw new BadRequestException("Choose active or cancelled");
        if (rx.getStatus() == status) return toPrescriptionResponse(rx);
        if (rx.getStatus() != Prescription.PrescriptionStatus.ACTIVE
                && rx.getStatus() != Prescription.PrescriptionStatus.CANCELLED)
            throw new ConflictException("This prescription can no longer be changed");
        if (status == Prescription.PrescriptionStatus.ACTIVE && rx.getExpiryDate() != null
                && rx.getExpiryDate().isBefore(LocalDate.now()))
            throw new ConflictException("An expired prescription cannot be reactivated");
        rx.setStatus(status);
        prescriptionRepository.save(rx);
        auditLogRepository.save(AuditLog.builder().user(rx.getDoctor())
                .action("PRESCRIPTION_STATUS_UPDATE").resourceType("Prescription").resourceId(rx.getId())
                .details("Status → " + status).build());
        notificationRepository.save(Notification.builder().user(rx.getPatient())
                .title("Prescription Updated")
                .message("Your prescription for " + rx.getMedicationName() + " is now " + status.name().toLowerCase(Locale.ROOT) + ".")
                .resource("prescription", rx.getId()).type(Notification.NotificationType.SYSTEM).build());
        wsService.sendUserNotification(rx.getPatient().getEmail());
        return toPrescriptionResponse(rx);
    }

    @Transactional
    public TriageResponse overrideTriageAssessment(Long triageId, String note,
                                                   TriageAssessment.UrgencyLevel newLevel, UserDetailsImpl doctor) {
        if (note==null || note.isBlank()) throw new BadRequestException("Clinical rationale is required");
        TriageAssessment t = triageRepository.findById(triageId)
                .orElseThrow(() -> new ResourceNotFoundException("Triage","id",triageId));
        if (t.getStatus() != TriageAssessment.AssessmentStatus.PENDING_REVIEW)
            throw new BadRequestException("This assessment has already been reviewed");
        boolean urgencyChanged = newLevel != null && newLevel != t.getUrgencyLevel();
        t.setStatus(urgencyChanged ? TriageAssessment.AssessmentStatus.OVERRIDDEN
                : TriageAssessment.AssessmentStatus.REVIEWED);
        t.setClinicianOverrideNote(note);
        t.setReviewedBy(userRepository.getReferenceById(doctor.getId()));
        t.setReviewedAt(LocalDateTime.now());
        if (urgencyChanged) {
            t.setUrgencyLevel(newLevel);
            queueRepository.findByTriageAssessmentId(triageId).ifPresent(entry -> {
                entry.setUrgencyLevel(newLevel);
                queueRepository.save(entry);
            });
        }
        triageRepository.save(t);
        auditLogRepository.save(AuditLog.builder().user(userRepository.getReferenceById(doctor.getId()))
                .action(urgencyChanged ? "TRIAGE_OVERRIDE" : "TRIAGE_REVIEW")
                .resourceType("TriageAssessment").resourceId(triageId)
                .details("Clinical rationale: " + note + (urgencyChanged ? " | New urgency: " + newLevel : "")).build());
        User patient = t.getPatient();
        notificationRepository.save(Notification.builder().user(patient)
                .title("Assessment Reviewed").message("A clinician reviewed your symptom assessment.")
                .resource("triage", t.getId())
                .type(Notification.NotificationType.TRIAGE_RESULT).build());
        wsService.sendUserNotification(patient.getEmail());
        if (urgencyChanged) wsService.broadcastQueueUpdate(getActiveQueue());
        return patientService.toTriageResponse(t);
    }

    public DoctorProfileResponse toDoctorResponse(DoctorProfile dp) {
        return DoctorProfileResponse.builder().id(dp.getId()).userId(dp.getUser().getId())
                .fullName(dp.getUser().getFullName()).email(dp.getUser().getEmail()).phone(dp.getUser().getPhone())
                .specialty(dp.getSpecialty()).licenseNumber(dp.getLicenseNumber()).department(dp.getDepartment())
                .qualifications(dp.getQualifications()).bio(dp.getBio()).available(dp.getAvailable())
                .createdAt(dp.getCreatedAt()).build();
    }

    public ConsultationNoteResponse toNoteResponse(ConsultationNote n) {
        return ConsultationNoteResponse.builder().id(n.getId())
                .patientId(n.getPatient().getId()).patientName(n.getPatient().getFullName())
                .doctorId(n.getDoctor().getId()).doctorName(n.getDoctor().getFullName())
                .appointmentId(n.getAppointment()!=null?n.getAppointment().getId():null)
                .subjective(n.getSubjective()).objective(n.getObjective()).assessment(n.getAssessment())
                .plan(n.getPlan()).diagnosis(n.getDiagnosis()).followUpInstructions(n.getFollowUpInstructions())
                .isPrivate(n.getIsPrivate()).createdAt(n.getCreatedAt()).updatedAt(n.getUpdatedAt()).build();
    }

    public PrescriptionResponse toPrescriptionResponse(Prescription rx) {
        return PrescriptionResponse.builder().id(rx.getId())
                .patientId(rx.getPatient().getId()).patientName(rx.getPatient().getFullName())
                .doctorId(rx.getDoctor().getId()).doctorName(rx.getDoctor().getFullName())
                .medicationName(rx.getMedicationName()).dosage(rx.getDosage()).frequency(rx.getFrequency())
                .duration(rx.getDuration()).instructions(rx.getInstructions())
                .prescribedDate(rx.getPrescribedDate()).expiryDate(rx.getExpiryDate())
                .status(rx.getStatus()).notes(rx.getNotes()).createdAt(rx.getCreatedAt()).build();
    }

    public QueueResponse toQueueResponse(PatientQueue q) {
        TriageAssessment t = q.getTriageAssessment();
        long waitMins = ChronoUnit.MINUTES.between(q.getCreatedAt(), LocalDateTime.now());
        return QueueResponse.builder().id(q.getId()).patientId(q.getPatient().getId())
                .patientName(q.getPatient().getFullName()).triageId(t.getId())
                .primarySymptom(t.getPrimarySymptom()).symptomDescription(t.getSymptomDescription())
                .urgencyLevel(q.getUrgencyLevel()).riskScore(t.getRiskScore())
                .recommendedSpecialty(t.getRecommendedSpecialty()).status(q.getStatus())
                .position(q.getPosition())
                .assignedDoctorId(q.getAssignedDoctor()!=null?q.getAssignedDoctor().getId():null)
                .assignedDoctorName(q.getAssignedDoctor()!=null?q.getAssignedDoctor().getFullName():null)
                .assignedNurseId(q.getAssignedNurse()!=null?q.getAssignedNurse().getId():null)
                .assignedNurseName(q.getAssignedNurse()!=null?q.getAssignedNurse().getFullName():null)
                .clinicianNote(q.getClinicianNote()).temperature(t.getTemperature())
                .heartRate(t.getHeartRate()).bloodPressure(t.getBloodPressure())
                .oxygenSaturation(t.getOxygenSaturation()).createdAt(q.getCreatedAt())
                .calledAt(q.getCalledAt()).startedAt(q.getStartedAt())
                .nursingCompletedAt(q.getNursingCompletedAt()).waitingMinutes(waitMins).build();
    }
}
