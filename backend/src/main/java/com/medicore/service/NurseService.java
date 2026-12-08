package com.medicore.service;

import com.medicore.dto.request.VitalSignsRequest;
import com.medicore.dto.response.*;
import com.medicore.entity.*;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.repository.*;
import com.medicore.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NurseService {

    private final UserRepository           userRepository;
    private final VitalSignsRepository     vitalSignsRepository;
    private final NurseProfileRepository   nurseProfileRepository;
    private final NotificationRepository   notificationRepository;
    private final TriageAssessmentRepository triageRepository;
    private final AuditLogRepository       auditLogRepository;

    @Transactional
    public VitalSignsResponse recordVitals(VitalSignsRequest req, UserDetailsImpl nurse) {
        User patient = userRepository.findById(req.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", req.getPatientId()));
        User nurseUser = userRepository.getReferenceById(nurse.getId());

        Double bmi = null;
        if (req.getWeight() != null && req.getHeight() != null && req.getHeight() > 0) {
            double heightM = req.getHeight() / 100.0;
            bmi = Math.round((req.getWeight() / (heightM * heightM)) * 10.0) / 10.0;
        }

        VitalSigns vs = VitalSigns.builder()
                .patient(patient)
                .recordedBy(nurseUser)
                .temperature(req.getTemperature())
                .heartRate(req.getHeartRate())
                .bloodPressure(req.getBloodPressure())
                .oxygenSaturation(req.getOxygenSaturation())
                .respiratoryRate(req.getRespiratoryRate())
                .weight(req.getWeight())
                .height(req.getHeight())
                .bmi(bmi)
                .source(req.getSource() != null ? req.getSource() : "STAFF_RECORDED")
                .notes(req.getNotes())
                .recordedAt(req.getRecordedAt() != null ? req.getRecordedAt() : LocalDateTime.now())
                .build();
        vitalSignsRepository.save(vs);

        // Auto-alert for critical vitals
        checkAndAlertAbnormalVitals(vs, patient, nurseUser);

        return toVitalsResponse(vs);
    }

    @Transactional(readOnly = true)
    public List<VitalSignsResponse> getPatientVitals(Long patientId) {
        return vitalSignsRepository.findByPatientIdOrderByRecordedAtDesc(patientId)
                .stream().map(this::toVitalsResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getNurseDashboardStats(UserDetailsImpl nurse) {
        long pendingAssessments = triageRepository.countByStatus(
                TriageAssessment.AssessmentStatus.PENDING_REVIEW);
        long unread = notificationRepository.countByUserIdAndIsReadFalse(nurse.getId());
        return DashboardStatsResponse.builder()
                .pendingAssessments(pendingAssessments)
                .unreadNotifications(unread)
                .build();
    }

    private void checkAndAlertAbnormalVitals(VitalSigns vs, User patient, User recordedBy) {
        StringBuilder alert = new StringBuilder();
        if (vs.getOxygenSaturation() != null && vs.getOxygenSaturation() < 90)
            alert.append("SpO2 critically low (").append(vs.getOxygenSaturation()).append("%). ");
        if (vs.getHeartRate() != null && (vs.getHeartRate() < 40 || vs.getHeartRate() > 150))
            alert.append("Heart rate abnormal (").append(vs.getHeartRate()).append(" bpm). ");
        if (vs.getTemperature() != null && (vs.getTemperature() < 35.0 || vs.getTemperature() > 39.5))
            alert.append("Temperature abnormal (").append(vs.getTemperature()).append("°C). ");

        if (!alert.isEmpty()) {
            // Notify all doctors (simplified — in production scope to assigned doctor)
            Notification notif = Notification.builder()
                    .user(recordedBy)
                    .title("⚠ Abnormal Vitals — " + patient.getFullName())
                    .message(alert.toString() + "Recorded by " + recordedBy.getFullName())
                    .type(Notification.NotificationType.VITALS_ALERT)
                    .build();
            notificationRepository.save(notif);

            auditLogRepository.save(AuditLog.builder()
                    .user(recordedBy)
                    .action("ABNORMAL_VITALS_ALERT")
                    .resourceType("VitalSigns")
                    .resourceId(vs.getId())
                    .details("Patient: " + patient.getFullName() + " | " + alert)
                    .build());
        }
    }

    public VitalSignsResponse toVitalsResponse(VitalSigns vs) {
        return VitalSignsResponse.builder()
                .id(vs.getId())
                .patientId(vs.getPatient().getId())
                .patientName(vs.getPatient().getFullName())
                .recordedByName(vs.getRecordedBy() != null ? vs.getRecordedBy().getFullName() : null)
                .temperature(vs.getTemperature())
                .heartRate(vs.getHeartRate())
                .bloodPressure(vs.getBloodPressure())
                .oxygenSaturation(vs.getOxygenSaturation())
                .respiratoryRate(vs.getRespiratoryRate())
                .weight(vs.getWeight())
                .height(vs.getHeight())
                .bmi(vs.getBmi())
                .source(vs.getSource())
                .notes(vs.getNotes())
                .recordedAt(vs.getRecordedAt())
                .createdAt(vs.getCreatedAt())
                .build();
    }
}
