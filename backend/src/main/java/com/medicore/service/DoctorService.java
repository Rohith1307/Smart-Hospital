package com.medicore.service;

import com.medicore.dto.request.ConsultationNoteRequest;
import com.medicore.dto.request.PrescriptionRequest;
import com.medicore.dto.request.QueueStatusUpdateRequest;
import com.medicore.dto.response.*;
import com.medicore.entity.*;
import com.medicore.exception.BadRequestException;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.repository.*;
import com.medicore.security.UserDetailsImpl;
import com.medicore.websocket.QueueWebSocketService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final UserRepository              userRepository;
    private final DoctorProfileRepository     doctorProfileRepository;
    private final PatientProfileRepository    patientProfileRepository;
    private final ConsultationNoteRepository  consultationNoteRepository;
    private final PrescriptionRepository      prescriptionRepository;
    private final AppointmentRepository       appointmentRepository;
    private final TriageAssessmentRepository  triageRepository;
    private final PatientQueueRepository      queueRepository;
    private final NotificationRepository      notificationRepository;
    private final AuditLogRepository          auditLogRepository;
    private final QueueWebSocketService       wsService;
    private final PatientService              patientService;

    // ---- Profile ----

    @Transactional(readOnly = true)
    public List<DoctorProfileResponse> getAllDoctors() {
        return doctorProfileRepository.findAll().stream()
                .map(this::toDoctorResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DoctorProfileResponse getDoctorById(Long doctorId) {
        DoctorProfile dp = doctorProfileRepository.findByUserId(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", doctorId));
        return toDoctorResponse(dp);
    }

    @Transactional(readOnly = true)
    public DoctorProfileResponse getMyProfile(UserDetailsImpl me) {
        DoctorProfile dp = doctorProfileRepository.findByUserId(me.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile", "userId", me.getId()));
        return toDoctorResponse(dp);
    }

    // ---- Dashboard stats ----

    @Transactional(readOnly = true)
    public DashboardStatsResponse getDoctorDashboardStats(UserDetailsImpl me) {
        List<PatientQueue.QueueStatus> activeStatuses =
                Arrays.asList(PatientQueue.QueueStatus.WAITING,
                              PatientQueue.QueueStatus.CALLED,
                              PatientQueue.QueueStatus.IN_PROGRESS);

        long pending = queueRepository.countByStatus(PatientQueue.QueueStatus.WAITING);
        long critical = queueRepository.countByUrgencyLevel(TriageAssessment.UrgencyLevel.CRITICAL);
        long high     = queueRepository.countByUrgencyLevel(TriageAssessment.UrgencyLevel.HIGH);

        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime todayEnd   = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        long todayAppts = appointmentRepository
                .findByDoctorIdAndAppointmentDateTimeBetween(me.getId(), todayStart, todayEnd).size();
        long completed  = appointmentRepository
                .countByDoctorIdAndStatus(me.getId(), Appointment.AppointmentStatus.COMPLETED);
        long unread     = notificationRepository.countByUserIdAndIsReadFalse(me.getId());

        return DashboardStatsResponse.builder()
                .todayAppointments(todayAppts)
                .pendingAssessments(pending)
                .criticalPatients(critical)
                .highPriorityPatients(high)
                .completedConsultations(completed)
                .unreadNotifications(unread)
                .build();
    }

    // ---- Patient queue ----

    @Transactional(readOnly = true)
    public List<QueueResponse> getActiveQueue() {
        List<PatientQueue.QueueStatus> active = Arrays.asList(
                PatientQueue.QueueStatus.WAITING,
                PatientQueue.QueueStatus.CALLED,
                PatientQueue.QueueStatus.IN_PROGRESS);
        return queueRepository.findByStatusInOrderByUrgencyLevelAscCreatedAtAsc(active)
                .stream().map(this::toQueueResponse).collect(Collectors.toList());
    }

    @Transactional
    public QueueResponse updateQueueStatus(Long queueId,
                                           QueueStatusUpdateRequest req,
                                           UserDetailsImpl doctor) {
        PatientQueue entry = queueRepository.findById(queueId)
                .orElseThrow(() -> new ResourceNotFoundException("Queue entry", "id", queueId));

        entry.setStatus(req.getStatus());
        if (req.getClinicianNote() != null) entry.setClinicianNote(req.getClinicianNote());

        if (req.getAssignedDoctorId() != null) {
            User assignedDoc = userRepository.findById(req.getAssignedDoctorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", req.getAssignedDoctorId()));
            entry.setAssignedDoctor(assignedDoc);
        }

        switch (req.getStatus()) {
            case CALLED       -> entry.setCalledAt(LocalDateTime.now());
            case IN_PROGRESS  -> entry.setStartedAt(LocalDateTime.now());
            case COMPLETED, CANCELLED -> entry.setCompletedAt(LocalDateTime.now());
            default -> {}
        }

        queueRepository.save(entry);

        // Audit important changes
        auditLogRepository.save(AuditLog.builder()
                .user(userRepository.getReferenceById(doctor.getId()))
                .action("QUEUE_STATUS_UPDATE")
                .resourceType("PatientQueue")
                .resourceId(queueId)
                .details("Status → " + req.getStatus() +
                         (req.getClinicianNote() != null ? " | Note: " + req.getClinicianNote() : ""))
                .build());

        // Broadcast updated queue
        List<QueueResponse> fullQueue = getActiveQueue();
        wsService.broadcastQueueUpdate(fullQueue);

        return toQueueResponse(entry);
    }

    // ---- Consultation notes ----

    @Transactional
    public ConsultationNoteResponse addConsultationNote(ConsultationNoteRequest req,
                                                        UserDetailsImpl doctor) {
        User patient = userRepository.findById(req.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", req.getPatientId()));
        User docUser = userRepository.getReferenceById(doctor.getId());

        Appointment appt = null;
        if (req.getAppointmentId() != null) {
            appt = appointmentRepository.findById(req.getAppointmentId()).orElse(null);
        }

        ConsultationNote note = ConsultationNote.builder()
                .patient(patient)
                .doctor(docUser)
                .appointment(appt)
                .subjective(req.getSubjective())
                .objective(req.getObjective())
                .assessment(req.getAssessment())
                .plan(req.getPlan())
                .diagnosis(req.getDiagnosis())
                .followUpInstructions(req.getFollowUpInstructions())
                .isPrivate(req.getIsPrivate() != null && req.getIsPrivate())
                .build();
        consultationNoteRepository.save(note);

        auditLogRepository.save(AuditLog.builder()
                .user(docUser)
                .action("CONSULTATION_NOTE_CREATED")
                .resourceType("ConsultationNote")
                .resourceId(note.getId())
                .details("Patient: " + patient.getFullName())
                .build());

        return toNoteResponse(note);
    }

    @Transactional(readOnly = true)
    public List<ConsultationNoteResponse> getPatientNotes(Long patientId, UserDetailsImpl doctor) {
        return consultationNoteRepository.findByPatientIdOrderByCreatedAtDesc(patientId)
                .stream().map(this::toNoteResponse).collect(Collectors.toList());
    }

    // ---- Prescriptions ----

    @Transactional
    public PrescriptionResponse createPrescription(PrescriptionRequest req, UserDetailsImpl doctor) {
        User patient = userRepository.findById(req.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", req.getPatientId()));
        User docUser = userRepository.getReferenceById(doctor.getId());

        Prescription rx = Prescription.builder()
                .patient(patient)
                .doctor(docUser)
                .medicationName(req.getMedicationName())
                .dosage(req.getDosage())
                .frequency(req.getFrequency())
                .duration(req.getDuration())
                .instructions(req.getInstructions())
                .prescribedDate(req.getPrescribedDate())
                .expiryDate(req.getExpiryDate())
                .notes(req.getNotes())
                .build();
        prescriptionRepository.save(rx);

        auditLogRepository.save(AuditLog.builder()
                .user(docUser)
                .action("PRESCRIPTION_CREATED")
                .resourceType("Prescription")
                .resourceId(rx.getId())
                .details("Medication: " + req.getMedicationName() + " | Patient: " + patient.getFullName())
                .build());

        return toPrescriptionResponse(rx);
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getPatientPrescriptions(Long patientId) {
        return prescriptionRepository.findByPatientIdOrderByCreatedAtDesc(patientId)
                .stream().map(this::toPrescriptionResponse).collect(Collectors.toList());
    }

    // ---- Triage override ----

    @Transactional
    public TriageResponse overrideTriageAssessment(Long triageId, String clinicianNote,
                                                   TriageAssessment.UrgencyLevel newLevel,
                                                   UserDetailsImpl doctor) {
        TriageAssessment t = triageRepository.findById(triageId)
                .orElseThrow(() -> new ResourceNotFoundException("Triage", "id", triageId));

        t.setStatus(TriageAssessment.AssessmentStatus.OVERRIDDEN);
        t.setClinicianOverrideNote(clinicianNote);
        t.setReviewedBy(userRepository.getReferenceById(doctor.getId()));
        t.setReviewedAt(LocalDateTime.now());
        if (newLevel != null) t.setUrgencyLevel(newLevel);
        triageRepository.save(t);

        auditLogRepository.save(AuditLog.builder()
                .user(userRepository.getReferenceById(doctor.getId()))
                .action("TRIAGE_OVERRIDE")
                .resourceType("TriageAssessment")
                .resourceId(triageId)
                .details("Override note: " + clinicianNote +
                         (newLevel != null ? " | New urgency: " + newLevel : ""))
                .build());

        return patientService.toTriageResponse(t);
    }

    // ---- Mappers ----

    public DoctorProfileResponse toDoctorResponse(DoctorProfile dp) {
        return DoctorProfileResponse.builder()
                .id(dp.getId())
                .userId(dp.getUser().getId())
                .fullName(dp.getUser().getFullName())
                .email(dp.getUser().getEmail())
                .phone(dp.getUser().getPhone())
                .specialty(dp.getSpecialty())
                .licenseNumber(dp.getLicenseNumber())
                .department(dp.getDepartment())
                .qualifications(dp.getQualifications())
                .bio(dp.getBio())
                .available(dp.getAvailable())
                .createdAt(dp.getCreatedAt())
                .build();
    }

    public ConsultationNoteResponse toNoteResponse(ConsultationNote n) {
        return ConsultationNoteResponse.builder()
                .id(n.getId())
                .patientId(n.getPatient().getId())
                .patientName(n.getPatient().getFullName())
                .doctorId(n.getDoctor().getId())
                .doctorName(n.getDoctor().getFullName())
                .appointmentId(n.getAppointment() != null ? n.getAppointment().getId() : null)
                .subjective(n.getSubjective())
                .objective(n.getObjective())
                .assessment(n.getAssessment())
                .plan(n.getPlan())
                .diagnosis(n.getDiagnosis())
                .followUpInstructions(n.getFollowUpInstructions())
                .isPrivate(n.getIsPrivate())
                .createdAt(n.getCreatedAt())
                .updatedAt(n.getUpdatedAt())
                .build();
    }

    public PrescriptionResponse toPrescriptionResponse(Prescription rx) {
        return PrescriptionResponse.builder()
                .id(rx.getId())
                .patientId(rx.getPatient().getId())
                .patientName(rx.getPatient().getFullName())
                .doctorId(rx.getDoctor().getId())
                .doctorName(rx.getDoctor().getFullName())
                .medicationName(rx.getMedicationName())
                .dosage(rx.getDosage())
                .frequency(rx.getFrequency())
                .duration(rx.getDuration())
                .instructions(rx.getInstructions())
                .prescribedDate(rx.getPrescribedDate())
                .expiryDate(rx.getExpiryDate())
                .status(rx.getStatus())
                .notes(rx.getNotes())
                .createdAt(rx.getCreatedAt())
                .build();
    }

    public QueueResponse toQueueResponse(PatientQueue q) {
        TriageAssessment t = q.getTriageAssessment();
        long waitingMins = ChronoUnit.MINUTES.between(q.getCreatedAt(), LocalDateTime.now());
        return QueueResponse.builder()
                .id(q.getId())
                .patientId(q.getPatient().getId())
                .patientName(q.getPatient().getFullName())
                .triageId(t.getId())
                .primarySymptom(t.getPrimarySymptom())
                .symptomDescription(t.getSymptomDescription())
                .urgencyLevel(q.getUrgencyLevel())
                .riskScore(t.getRiskScore())
                .recommendedSpecialty(t.getRecommendedSpecialty())
                .status(q.getStatus())
                .position(q.getPosition())
                .assignedDoctorId(q.getAssignedDoctor() != null ? q.getAssignedDoctor().getId() : null)
                .assignedDoctorName(q.getAssignedDoctor() != null ? q.getAssignedDoctor().getFullName() : null)
                .clinicianNote(q.getClinicianNote())
                .temperature(t.getTemperature())
                .heartRate(t.getHeartRate())
                .bloodPressure(t.getBloodPressure())
                .oxygenSaturation(t.getOxygenSaturation())
                .createdAt(q.getCreatedAt())
                .calledAt(q.getCalledAt())
                .startedAt(q.getStartedAt())
                .waitingMinutes(waitingMins)
                .build();
    }
}
