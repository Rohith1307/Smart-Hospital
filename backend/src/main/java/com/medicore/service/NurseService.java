package com.medicore.service;

import com.medicore.dto.request.VitalSignsRequest;
import com.medicore.dto.response.*;
import com.medicore.entity.*;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.exception.ConflictException;
import com.medicore.repository.*;
import com.medicore.websocket.QueueWebSocketService;
import com.medicore.security.UserDetailsImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.Arrays;
import java.util.stream.Collectors;

@Service
public class NurseService {
    private final UserRepository userRepository;
    private final VitalSignsRepository vitalSignsRepository;
    private final NotificationRepository notificationRepository;
    private final TriageAssessmentRepository triageRepository;
    private final AuditLogRepository auditLogRepository;
    private final QueueWebSocketService wsService;
    private final PatientQueueRepository queueRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorService doctorService;
    private final PatientService patientService;

    private static final List<PatientQueue.QueueStatus> ACTIVE_STATUSES = Arrays.asList(
            PatientQueue.QueueStatus.WAITING, PatientQueue.QueueStatus.CALLED,
            PatientQueue.QueueStatus.IN_PROGRESS);
    private static final Set<Appointment.AppointmentStatus> UPCOMING_STATUSES = Set.of(
            Appointment.AppointmentStatus.SCHEDULED, Appointment.AppointmentStatus.CONFIRMED,
            Appointment.AppointmentStatus.IN_PROGRESS);

    public NurseService(UserRepository u, VitalSignsRepository vs, NotificationRepository n,
                        TriageAssessmentRepository t, AuditLogRepository a, QueueWebSocketService ws,
                        PatientQueueRepository q, AppointmentRepository ap, DoctorService d, PatientService ps) {
        this.userRepository=u; this.vitalSignsRepository=vs; this.notificationRepository=n;
        this.triageRepository=t; this.auditLogRepository=a; this.wsService=ws;
        this.queueRepository=q; this.appointmentRepository=ap; this.doctorService=d; this.patientService=ps;
    }

    @Transactional(readOnly=true)
    public List<QueueResponse> getMyAssignments(UserDetailsImpl nurse) {
        return queueRepository.findByAssignedNurseIdAndStatusInOrderByPositionAsc(
                nurse.getId(), ACTIVE_STATUSES).stream()
                .filter(q -> q.getNursingCompletedAt() == null)
                .map(doctorService::toQueueResponse).toList();
    }

    @Transactional(readOnly=true)
    public List<NursePatientHistoryResponse> getMyCompletedPatients(UserDetailsImpl nurse) {
        return queueRepository.findByAssignedNurseIdAndNursingCompletedAtIsNotNullOrderByNursingCompletedAtDesc(nurse.getId())
                .stream()
                .collect(Collectors.toMap(q -> q.getPatient().getId(),
                        q -> new NursePatientHistoryResponse(q.getPatient().getId(),
                                q.getPatient().getFullName(), q.getNursingCompletedAt()),
                        (first, duplicate) -> first, java.util.LinkedHashMap::new))
                .values().stream().toList();
    }

    @Transactional(readOnly=true)
    public List<AppointmentResponse> getMyAppointments(UserDetailsImpl nurse) {
        List<Long> patientIds = queueRepository.findByAssignedNurseIdAndStatusInOrderByPositionAsc(
                nurse.getId(), ACTIVE_STATUSES).stream()
                .filter(q -> q.getNursingCompletedAt() == null)
                .map(q -> q.getPatient().getId()).distinct().toList();
        if (patientIds.isEmpty()) return List.of();
        return appointmentRepository.findByPatientIdInAndAppointmentDateTimeAfterOrderByAppointmentDateTimeAsc(
                patientIds, LocalDateTime.now()).stream()
                .filter(a -> UPCOMING_STATUSES.contains(a.getStatus()))
                .map(patientService::toAppointmentResponse).toList();
    }

    @Transactional
    public QueueResponse claimQueueEntry(Long queueId, UserDetailsImpl nurse) {
        PatientQueue entry = queueRepository.findByIdForUpdate(queueId)
                .orElseThrow(() -> new ResourceNotFoundException("QueueEntry", "id", queueId));
        if (!ACTIVE_STATUSES.contains(entry.getStatus()))
            throw new ConflictException("This queue entry is no longer active");
        if (entry.getNursingCompletedAt() != null)
            throw new ConflictException("Nursing care is already complete for this queue entry");
        if (entry.getAssignedNurse()!=null) {
            if (entry.getAssignedNurse().getId().equals(nurse.getId())) return doctorService.toQueueResponse(entry);
            throw new ConflictException("This patient is already assigned to another nurse");
        }
        User nurseUser = userRepository.getReferenceById(nurse.getId());
        entry.setAssignedNurse(nurseUser);
        queueRepository.save(entry);
        auditLogRepository.save(AuditLog.builder().user(nurseUser).action("QUEUE_NURSE_CLAIM")
                .resourceType("PatientQueue").resourceId(queueId).details("Patient: "+entry.getPatient().getId()).build());
        wsService.broadcastQueueUpdate(doctorService.getActiveQueue());
        return doctorService.toQueueResponse(entry);
    }

    @Transactional
    public QueueResponse releaseQueueEntry(Long queueId, UserDetailsImpl nurse) {
        PatientQueue entry = queueRepository.findByIdForUpdate(queueId)
                .orElseThrow(() -> new ResourceNotFoundException("QueueEntry", "id", queueId));
        if (entry.getAssignedNurse()==null || !entry.getAssignedNurse().getId().equals(nurse.getId()))
            throw new ConflictException("Only the assigned nurse can release this patient");
        if (entry.getNursingCompletedAt() != null)
            throw new ConflictException("Nursing care is already complete for this queue entry");
        entry.setAssignedNurse(null);
        queueRepository.save(entry);
        auditLogRepository.save(AuditLog.builder().user(userRepository.getReferenceById(nurse.getId()))
                .action("QUEUE_NURSE_RELEASE").resourceType("PatientQueue").resourceId(queueId)
                .details("Patient: "+entry.getPatient().getId()).build());
        wsService.broadcastQueueUpdate(doctorService.getActiveQueue());
        return doctorService.toQueueResponse(entry);
    }

    @Transactional
    public QueueResponse completeNursingCare(Long queueId, UserDetailsImpl nurse) {
        PatientQueue entry = queueRepository.findByIdForUpdate(queueId)
                .orElseThrow(() -> new ResourceNotFoundException("QueueEntry", "id", queueId));
        if (!ACTIVE_STATUSES.contains(entry.getStatus()))
            throw new ConflictException("This queue entry is no longer active");
        if (entry.getAssignedNurse() == null || !entry.getAssignedNurse().getId().equals(nurse.getId()))
            throw new ConflictException("Only the assigned nurse can finish nursing care");
        if (entry.getNursingCompletedAt() != null)
            return doctorService.toQueueResponse(entry);
        entry.setNursingCompletedAt(LocalDateTime.now());
        queueRepository.save(entry);
        auditLogRepository.save(AuditLog.builder().user(userRepository.getReferenceById(nurse.getId()))
                .action("QUEUE_NURSING_COMPLETE").resourceType("PatientQueue").resourceId(queueId)
                .details("Patient: " + entry.getPatient().getId()).build());
        wsService.broadcastQueueUpdate(doctorService.getActiveQueue());
        return doctorService.toQueueResponse(entry);
    }

    @Transactional
    public VitalSignsResponse recordVitals(VitalSignsRequest req, UserDetailsImpl nurse) {
        patientService.requirePatientAccess(req.getPatientId(), nurse);
        User patient = userRepository.findById(req.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient","id",req.getPatientId()));
        patientService.requirePatientAccount(patient);
        User nurseUser = userRepository.getReferenceById(nurse.getId());

        Double bmi = null;
        if (req.getWeight()!=null && req.getHeight()!=null && req.getHeight()>0) {
            double hm = req.getHeight()/100.0;
            bmi = Math.round((req.getWeight()/(hm*hm))*10.0)/10.0;
        }

        VitalSigns vs = VitalSigns.builder().patient(patient).recordedBy(nurseUser)
                .temperature(req.getTemperature()).heartRate(req.getHeartRate())
                .bloodPressure(req.getBloodPressure() != null && !req.getBloodPressure().isBlank()
                        ? req.getBloodPressure() : null).oxygenSaturation(req.getOxygenSaturation())
                .respiratoryRate(req.getRespiratoryRate()).weight(req.getWeight()).height(req.getHeight())
                .bmi(bmi).source(req.getSource()!=null?req.getSource():"STAFF_RECORDED").notes(req.getNotes())
                .recordedAt(req.getRecordedAt()!=null?req.getRecordedAt():LocalDateTime.now()).build();
        vitalSignsRepository.save(vs);
        checkAbnormalVitals(vs, patient, nurseUser);
        return toVitalsResponse(vs);
    }

    @Transactional(readOnly=true)
    public List<VitalSignsResponse> getPatientVitals(Long patientId, UserDetailsImpl viewer) {
        patientService.requirePatientAccess(patientId, viewer);
        return vitalSignsRepository.findByPatientIdOrderByRecordedAtDesc(patientId)
                .stream().map(this::toVitalsResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly=true)
    public DashboardStatsResponse getNurseDashboardStats(UserDetailsImpl nurse) {
        long pending = triageRepository.countByStatus(TriageAssessment.AssessmentStatus.PENDING_REVIEW);
        long unread = notificationRepository.countByUserIdAndIsReadFalse(nurse.getId());
        long assigned = queueRepository.findByAssignedNurseIdAndStatusInOrderByPositionAsc(
                nurse.getId(), ACTIVE_STATUSES).stream()
                .filter(q -> q.getNursingCompletedAt() == null)
                .map(q -> q.getPatient().getId()).distinct().count();
        return DashboardStatsResponse.builder().pendingAssessments(pending).assignedPatients(assigned)
                .unreadNotifications(unread).build();
    }

    private void checkAbnormalVitals(VitalSigns vs, User patient, User recordedBy) {
        StringBuilder alert = new StringBuilder();
        if (vs.getOxygenSaturation()!=null && vs.getOxygenSaturation()<90)
            alert.append("SpO2 critically low (").append(vs.getOxygenSaturation()).append("%). ");
        if (vs.getHeartRate()!=null && (vs.getHeartRate()<40||vs.getHeartRate()>150))
            alert.append("Heart rate abnormal (").append(vs.getHeartRate()).append(" bpm). ");
        if (vs.getTemperature()!=null && (vs.getTemperature()<35.0||vs.getTemperature()>39.5))
            alert.append("Temperature abnormal (").append(vs.getTemperature()).append("°C). ");
        if (!alert.isEmpty()) {
            notificationRepository.save(Notification.builder().user(recordedBy)
                    .title("⚠ Abnormal Vitals — "+patient.getFullName())
                    .message(alert.toString()).resource("vitals", vs.getId())
                    .type(Notification.NotificationType.VITALS_ALERT).build());
            wsService.sendUserNotification(recordedBy.getEmail());
            auditLogRepository.save(AuditLog.builder().user(recordedBy)
                    .action("ABNORMAL_VITALS_ALERT").resourceType("VitalSigns").resourceId(vs.getId())
                    .details("Patient: "+patient.getFullName()+" | "+alert).build());
        }
    }

    public VitalSignsResponse toVitalsResponse(VitalSigns vs) {
        return VitalSignsResponse.builder().id(vs.getId())
                .patientId(vs.getPatient().getId()).patientName(vs.getPatient().getFullName())
                .recordedByName(vs.getRecordedBy()!=null?vs.getRecordedBy().getFullName():null)
                .temperature(vs.getTemperature()).heartRate(vs.getHeartRate()).bloodPressure(vs.getBloodPressure())
                .oxygenSaturation(vs.getOxygenSaturation()).respiratoryRate(vs.getRespiratoryRate())
                .weight(vs.getWeight()).height(vs.getHeight()).bmi(vs.getBmi())
                .source(vs.getSource()).notes(vs.getNotes()).recordedAt(vs.getRecordedAt())
                .createdAt(vs.getCreatedAt()).build();
    }
}
