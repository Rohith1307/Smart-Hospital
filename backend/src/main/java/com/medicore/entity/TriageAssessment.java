package com.medicore.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "triage_assessments", indexes = {
    @Index(name = "idx_triage_patient", columnList = "patient_id"),
    @Index(name = "idx_triage_created", columnList = "createdAt")
})
public class TriageAssessment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @Column(nullable = false, length = 200) private String primarySymptom;
    @Column(columnDefinition = "TEXT") private String symptomDescription;
    @Column(length = 100) private String symptomDuration;
    @Column(nullable = false) private Integer severityScore;

    private Double temperature;
    private Integer heartRate;
    private String bloodPressure;
    private Integer oxygenSaturation;
    private Integer respiratoryRate;
    private Integer age;

    @Column(columnDefinition = "TEXT") private String relevantHistory;
    @Column(columnDefinition = "TEXT") private String allergies;
    @Column(columnDefinition = "TEXT") private String currentMedications;

    @Enumerated(EnumType.STRING) @Column(length = 20)
    private UrgencyLevel urgencyLevel;

    private Integer riskScore;
    @Column(length = 50) private String scoreType;
    @Column(length = 100) private String recommendedSpecialty;
    @Column(columnDefinition = "TEXT") private String riskFactors;
    @Column(length = 200) private String recommendedAction;
    @Column(nullable = false) private Boolean requiresHumanReview = true;
    @Column(length = 50) private String modelVersion;

    @Enumerated(EnumType.STRING) @Column(length = 20)
    private AssessmentStatus status = AssessmentStatus.PENDING_REVIEW;

    @Column(columnDefinition = "TEXT") private String clinicianOverrideNote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @CreationTimestamp @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    public enum UrgencyLevel { CRITICAL, HIGH, MODERATE, LOW }
    public enum AssessmentStatus { PENDING_REVIEW, REVIEWED, OVERRIDDEN, CLOSED }

    public TriageAssessment() {}
    public Long getId() { return id; }
    public User getPatient() { return patient; }
    public void setPatient(User patient) { this.patient = patient; }
    public String getPrimarySymptom() { return primarySymptom; }
    public void setPrimarySymptom(String v) { this.primarySymptom = v; }
    public String getSymptomDescription() { return symptomDescription; }
    public void setSymptomDescription(String v) { this.symptomDescription = v; }
    public String getSymptomDuration() { return symptomDuration; }
    public void setSymptomDuration(String v) { this.symptomDuration = v; }
    public Integer getSeverityScore() { return severityScore; }
    public void setSeverityScore(Integer v) { this.severityScore = v; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double v) { this.temperature = v; }
    public Integer getHeartRate() { return heartRate; }
    public void setHeartRate(Integer v) { this.heartRate = v; }
    public String getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(String v) { this.bloodPressure = v; }
    public Integer getOxygenSaturation() { return oxygenSaturation; }
    public void setOxygenSaturation(Integer v) { this.oxygenSaturation = v; }
    public Integer getRespiratoryRate() { return respiratoryRate; }
    public void setRespiratoryRate(Integer v) { this.respiratoryRate = v; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getRelevantHistory() { return relevantHistory; }
    public void setRelevantHistory(String v) { this.relevantHistory = v; }
    public String getAllergies() { return allergies; }
    public void setAllergies(String v) { this.allergies = v; }
    public String getCurrentMedications() { return currentMedications; }
    public void setCurrentMedications(String v) { this.currentMedications = v; }
    public UrgencyLevel getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(UrgencyLevel v) { this.urgencyLevel = v; }
    public Integer getRiskScore() { return riskScore; }
    public void setRiskScore(Integer v) { this.riskScore = v; }
    public String getScoreType() { return scoreType; }
    public void setScoreType(String v) { this.scoreType = v; }
    public String getRecommendedSpecialty() { return recommendedSpecialty; }
    public void setRecommendedSpecialty(String v) { this.recommendedSpecialty = v; }
    public String getRiskFactors() { return riskFactors; }
    public void setRiskFactors(String v) { this.riskFactors = v; }
    public String getRecommendedAction() { return recommendedAction; }
    public void setRecommendedAction(String v) { this.recommendedAction = v; }
    public Boolean getRequiresHumanReview() { return requiresHumanReview; }
    public void setRequiresHumanReview(Boolean v) { this.requiresHumanReview = v; }
    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String v) { this.modelVersion = v; }
    public AssessmentStatus getStatus() { return status; }
    public void setStatus(AssessmentStatus v) { this.status = v; }
    public String getClinicianOverrideNote() { return clinicianOverrideNote; }
    public void setClinicianOverrideNote(String v) { this.clinicianOverrideNote = v; }
    public User getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(User v) { this.reviewedBy = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime v) { this.reviewedAt = v; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final TriageAssessment t = new TriageAssessment();
        public Builder patient(User v) { t.patient = v; return this; }
        public Builder primarySymptom(String v) { t.primarySymptom = v; return this; }
        public Builder symptomDescription(String v) { t.symptomDescription = v; return this; }
        public Builder symptomDuration(String v) { t.symptomDuration = v; return this; }
        public Builder severityScore(Integer v) { t.severityScore = v; return this; }
        public Builder temperature(Double v) { t.temperature = v; return this; }
        public Builder heartRate(Integer v) { t.heartRate = v; return this; }
        public Builder bloodPressure(String v) { t.bloodPressure = v; return this; }
        public Builder oxygenSaturation(Integer v) { t.oxygenSaturation = v; return this; }
        public Builder respiratoryRate(Integer v) { t.respiratoryRate = v; return this; }
        public Builder age(Integer v) { t.age = v; return this; }
        public Builder relevantHistory(String v) { t.relevantHistory = v; return this; }
        public Builder allergies(String v) { t.allergies = v; return this; }
        public Builder currentMedications(String v) { t.currentMedications = v; return this; }
        public TriageAssessment build() { return t; }
    }
}
