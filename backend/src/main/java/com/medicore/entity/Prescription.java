package com.medicore.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "prescriptions", indexes = {
    @Index(name = "idx_rx_patient", columnList = "patient_id"),
    @Index(name = "idx_rx_doctor",  columnList = "doctor_id")
})
public class Prescription {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private User doctor;

    @Column(nullable = false, length = 200) private String medicationName;
    @Column(length = 100) private String dosage;
    @Column(length = 100) private String frequency;
    @Column(length = 100) private String duration;
    @Column(columnDefinition = "TEXT") private String instructions;
    @Column(nullable = false) private LocalDate prescribedDate;
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING) @Column(length = 20)
    private PrescriptionStatus status = PrescriptionStatus.ACTIVE;

    @Column(columnDefinition = "TEXT") private String notes;
    private LocalDateTime hiddenFromDoctorAt;
    private LocalDateTime hiddenFromPatientAt;

    @CreationTimestamp @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum PrescriptionStatus { ACTIVE, COMPLETED, CANCELLED, EXPIRED }

    public Prescription() {}
    public Long getId() { return id; }
    public User getPatient() { return patient; }
    public void setPatient(User patient) { this.patient = patient; }
    public User getDoctor() { return doctor; }
    public void setDoctor(User doctor) { this.doctor = doctor; }
    public String getMedicationName() { return medicationName; }
    public void setMedicationName(String v) { this.medicationName = v; }
    public String getDosage() { return dosage; }
    public void setDosage(String v) { this.dosage = v; }
    public String getFrequency() { return frequency; }
    public void setFrequency(String v) { this.frequency = v; }
    public String getDuration() { return duration; }
    public void setDuration(String v) { this.duration = v; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String v) { this.instructions = v; }
    public LocalDate getPrescribedDate() { return prescribedDate; }
    public void setPrescribedDate(LocalDate v) { this.prescribedDate = v; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate v) { this.expiryDate = v; }
    public PrescriptionStatus getStatus() { return status; }
    public void setStatus(PrescriptionStatus v) { this.status = v; }
    public String getNotes() { return notes; }
    public void setNotes(String v) { this.notes = v; }
    public LocalDateTime getHiddenFromDoctorAt() { return hiddenFromDoctorAt; }
    public void setHiddenFromDoctorAt(LocalDateTime v) { this.hiddenFromDoctorAt = v; }
    public LocalDateTime getHiddenFromPatientAt() { return hiddenFromPatientAt; }
    public void setHiddenFromPatientAt(LocalDateTime v) { this.hiddenFromPatientAt = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final Prescription p = new Prescription();
        public Builder patient(User v) { p.patient = v; return this; }
        public Builder doctor(User v) { p.doctor = v; return this; }
        public Builder medicationName(String v) { p.medicationName = v; return this; }
        public Builder dosage(String v) { p.dosage = v; return this; }
        public Builder frequency(String v) { p.frequency = v; return this; }
        public Builder duration(String v) { p.duration = v; return this; }
        public Builder instructions(String v) { p.instructions = v; return this; }
        public Builder prescribedDate(LocalDate v) { p.prescribedDate = v; return this; }
        public Builder expiryDate(LocalDate v) { p.expiryDate = v; return this; }
        public Builder notes(String v) { p.notes = v; return this; }
        public Prescription build() { return p; }
    }
}
