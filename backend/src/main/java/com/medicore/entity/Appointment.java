package com.medicore.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments", indexes = {
    @Index(name = "idx_appt_patient", columnList = "patient_id"),
    @Index(name = "idx_appt_doctor",  columnList = "doctor_id"),
    @Index(name = "idx_appt_datetime",columnList = "appointmentDateTime")
})
public class Appointment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private User doctor;

    @Column(nullable = false) private LocalDateTime appointmentDateTime;
    @Column(length = 100) private String specialty;
    @Column(length = 200) private String reason;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

    @Column(columnDefinition = "TEXT") private String notes;
    private LocalDateTime hiddenFromDoctorAt;
    private LocalDateTime hiddenFromPatientAt;

    @CreationTimestamp @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum AppointmentStatus { SCHEDULED, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED, NO_SHOW }

    public Appointment() {}
    public Long getId() { return id; }
    public User getPatient() { return patient; }
    public void setPatient(User patient) { this.patient = patient; }
    public User getDoctor() { return doctor; }
    public void setDoctor(User doctor) { this.doctor = doctor; }
    public LocalDateTime getAppointmentDateTime() { return appointmentDateTime; }
    public void setAppointmentDateTime(LocalDateTime v) { this.appointmentDateTime = v; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getHiddenFromDoctorAt() { return hiddenFromDoctorAt; }
    public void setHiddenFromDoctorAt(LocalDateTime at) { this.hiddenFromDoctorAt = at; }
    public LocalDateTime getHiddenFromPatientAt() { return hiddenFromPatientAt; }
    public void setHiddenFromPatientAt(LocalDateTime at) { this.hiddenFromPatientAt = at; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final Appointment a = new Appointment();
        public Builder patient(User v) { a.patient = v; return this; }
        public Builder doctor(User v) { a.doctor = v; return this; }
        public Builder appointmentDateTime(LocalDateTime v) { a.appointmentDateTime = v; return this; }
        public Builder specialty(String v) { a.specialty = v; return this; }
        public Builder reason(String v) { a.reason = v; return this; }
        public Appointment build() { return a; }
    }
}
