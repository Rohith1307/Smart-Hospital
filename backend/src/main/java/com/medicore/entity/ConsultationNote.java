package com.medicore.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "consultation_notes", indexes = {
    @Index(name = "idx_consult_patient", columnList = "patient_id"),
    @Index(name = "idx_consult_doctor",  columnList = "doctor_id")
})
public class ConsultationNote {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private User doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

    @Column(nullable = false, columnDefinition = "TEXT") private String subjective;
    @Column(columnDefinition = "TEXT") private String objective;
    @Column(columnDefinition = "TEXT") private String assessment;
    @Column(columnDefinition = "TEXT") private String plan;
    @Column(columnDefinition = "TEXT") private String diagnosis;
    @Column(columnDefinition = "TEXT") private String followUpInstructions;
    @Column(nullable = false) private Boolean isPrivate = false;
    private LocalDateTime hiddenFromDoctorAt;
    private LocalDateTime hiddenFromPatientAt;

    @CreationTimestamp @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp @Column(nullable = false)
    private LocalDateTime updatedAt;

    public ConsultationNote() {}
    public Long getId() { return id; }
    public User getPatient() { return patient; }
    public void setPatient(User patient) { this.patient = patient; }
    public User getDoctor() { return doctor; }
    public void setDoctor(User doctor) { this.doctor = doctor; }
    public Appointment getAppointment() { return appointment; }
    public void setAppointment(Appointment appointment) { this.appointment = appointment; }
    public String getSubjective() { return subjective; }
    public void setSubjective(String v) { this.subjective = v; }
    public String getObjective() { return objective; }
    public void setObjective(String v) { this.objective = v; }
    public String getAssessment() { return assessment; }
    public void setAssessment(String v) { this.assessment = v; }
    public String getPlan() { return plan; }
    public void setPlan(String v) { this.plan = v; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String v) { this.diagnosis = v; }
    public String getFollowUpInstructions() { return followUpInstructions; }
    public void setFollowUpInstructions(String v) { this.followUpInstructions = v; }
    public Boolean getIsPrivate() { return isPrivate; }
    public void setIsPrivate(Boolean v) { this.isPrivate = v; }
    public LocalDateTime getHiddenFromDoctorAt() { return hiddenFromDoctorAt; }
    public void setHiddenFromDoctorAt(LocalDateTime v) { this.hiddenFromDoctorAt = v; }
    public LocalDateTime getHiddenFromPatientAt() { return hiddenFromPatientAt; }
    public void setHiddenFromPatientAt(LocalDateTime v) { this.hiddenFromPatientAt = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final ConsultationNote n = new ConsultationNote();
        public Builder patient(User v) { n.patient = v; return this; }
        public Builder doctor(User v) { n.doctor = v; return this; }
        public Builder appointment(Appointment v) { n.appointment = v; return this; }
        public Builder subjective(String v) { n.subjective = v; return this; }
        public Builder objective(String v) { n.objective = v; return this; }
        public Builder assessment(String v) { n.assessment = v; return this; }
        public Builder plan(String v) { n.plan = v; return this; }
        public Builder diagnosis(String v) { n.diagnosis = v; return this; }
        public Builder followUpInstructions(String v) { n.followUpInstructions = v; return this; }
        public Builder isPrivate(Boolean v) { n.isPrivate = v; return this; }
        public ConsultationNote build() { return n; }
    }
}
