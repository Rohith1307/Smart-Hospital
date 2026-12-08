package com.medicore.dto.response;

import com.medicore.entity.PatientQueue;
import com.medicore.entity.TriageAssessment;
import lombok.*;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class QueueResponse {
    private Long id;
    private Long patientId;
    private String patientName;
    private Integer patientAge;
    private Long triageId;
    private String primarySymptom;
    private String symptomDescription;
    private TriageAssessment.UrgencyLevel urgencyLevel;
    private Integer riskScore;
    private String recommendedSpecialty;
    private PatientQueue.QueueStatus status;
    private Integer position;
    private Long assignedDoctorId;
    private String assignedDoctorName;
    private String clinicianNote;

    // Vitals summary
    private Double temperature;
    private Integer heartRate;
    private String bloodPressure;
    private Integer oxygenSaturation;

    private LocalDateTime createdAt;    // when entered queue
    private LocalDateTime calledAt;
    private LocalDateTime startedAt;

    // Computed: minutes waiting
    private Long waitingMinutes;
}
