package com.medicore.dto.response;

import com.medicore.entity.TriageAssessment;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TriageResponse {
    private Long id;
    private Long patientId;
    private String patientName;

    // Input summary
    private String primarySymptom;
    private String symptomDescription;
    private String symptomDuration;
    private Integer severityScore;
    private Integer age;

    // Vitals
    private Double temperature;
    private Integer heartRate;
    private String bloodPressure;
    private Integer oxygenSaturation;
    private Integer respiratoryRate;

    // AI Result
    private TriageAssessment.UrgencyLevel urgencyLevel;
    private Integer riskScore;
    private String scoreType;
    private String recommendedSpecialty;
    private List<String> riskFactors;
    private String recommendedAction;
    private Boolean requiresHumanReview;
    private String modelVersion;

    // Workflow
    private TriageAssessment.AssessmentStatus status;
    private String clinicianOverrideNote;
    private String reviewedByName;

    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    // Safety disclaimer always returned
    private final String disclaimer =
        "This assessment is a decision-support tool for qualified clinical staff. " +
        "It does not constitute a medical diagnosis. If you believe you are experiencing " +
        "a medical emergency, contact emergency services immediately.";
}
