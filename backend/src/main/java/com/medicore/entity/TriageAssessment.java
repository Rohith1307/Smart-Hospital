package com.medicore.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "triage_assessments", indexes = {
        @Index(name = "idx_triage_patient", columnList = "patient_id"),
        @Index(name = "idx_triage_created", columnList = "createdAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TriageAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    // --- Symptoms Input ---
    @Column(nullable = false, length = 200)
    private String primarySymptom;

    @Column(columnDefinition = "TEXT")
    private String symptomDescription;

    @Column(length = 100)
    private String symptomDuration;

    @Column(nullable = false)
    private Integer severityScore; // 1-10 patient-reported

    // --- Vitals ---
    private Double temperature;
    private Integer heartRate;
    private String bloodPressure;
    private Integer oxygenSaturation;
    private Integer respiratoryRate;

    // --- Patient Context ---
    private Integer age;

    @Column(columnDefinition = "TEXT")
    private String relevantHistory;

    @Column(columnDefinition = "TEXT")
    private String allergies;

    @Column(columnDefinition = "TEXT")
    private String currentMedications;

    // --- AI Assessment Result ---
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private UrgencyLevel urgencyLevel;

    private Integer riskScore;

    @Column(length = 50)
    private String scoreType;

    @Column(length = 100)
    private String recommendedSpecialty;

    @Column(columnDefinition = "TEXT")
    private String riskFactors;

    @Column(length = 200)
    private String recommendedAction;

    @Column(nullable = false)
    @Builder.Default
    private Boolean requiresHumanReview = true;

    @Column(length = 50)
    private String modelVersion;

    // --- Workflow ---
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private AssessmentStatus status = AssessmentStatus.PENDING_REVIEW;

    @Column(columnDefinition = "TEXT")
    private String clinicianOverrideNote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime reviewedAt;

    public enum UrgencyLevel {
        CRITICAL, HIGH, MODERATE, LOW
    }

    public enum AssessmentStatus {
        PENDING_REVIEW, REVIEWED, OVERRIDDEN, CLOSED
    }
}
