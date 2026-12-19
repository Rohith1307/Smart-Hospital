package com.medicore.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "patient_queue", indexes = {
    @Index(name = "idx_queue_status",   columnList = "status"),
    @Index(name = "idx_queue_urgency",  columnList = "urgencyLevel"),
    @Index(name = "idx_queue_patient",  columnList = "patient_id"),
    @Index(name = "idx_queue_nurse",    columnList = "assigned_nurse_id")
})
public class PatientQueue {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "triage_id", nullable = false, unique = true)
    private TriageAssessment triageAssessment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_doctor_id")
    private User assignedDoctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_nurse_id")
    private User assignedNurse;

    @Enumerated(EnumType.STRING) @Column(length = 20, nullable = false)
    private TriageAssessment.UrgencyLevel urgencyLevel;

    @Enumerated(EnumType.STRING) @Column(length = 30, nullable = false)
    private QueueStatus status = QueueStatus.WAITING;

    @Column(nullable = false) private Integer position;
    private LocalDateTime calledAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime nursingCompletedAt;
    @Column(columnDefinition = "TEXT") private String clinicianNote;

    @CreationTimestamp @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum QueueStatus { WAITING, CALLED, IN_PROGRESS, COMPLETED, CANCELLED, ON_HOLD }

    public PatientQueue() {}
    public Long getId() { return id; }
    public TriageAssessment getTriageAssessment() { return triageAssessment; }
    public void setTriageAssessment(TriageAssessment v) { this.triageAssessment = v; }
    public User getPatient() { return patient; }
    public void setPatient(User patient) { this.patient = patient; }
    public User getAssignedDoctor() { return assignedDoctor; }
    public void setAssignedDoctor(User v) { this.assignedDoctor = v; }
    public User getAssignedNurse() { return assignedNurse; }
    public void setAssignedNurse(User v) { this.assignedNurse = v; }
    public TriageAssessment.UrgencyLevel getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(TriageAssessment.UrgencyLevel v) { this.urgencyLevel = v; }
    public QueueStatus getStatus() { return status; }
    public void setStatus(QueueStatus v) { this.status = v; }
    public Integer getPosition() { return position; }
    public void setPosition(Integer position) { this.position = position; }
    public LocalDateTime getCalledAt() { return calledAt; }
    public void setCalledAt(LocalDateTime v) { this.calledAt = v; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime v) { this.startedAt = v; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime v) { this.completedAt = v; }
    public LocalDateTime getNursingCompletedAt() { return nursingCompletedAt; }
    public void setNursingCompletedAt(LocalDateTime v) { this.nursingCompletedAt = v; }
    public String getClinicianNote() { return clinicianNote; }
    public void setClinicianNote(String v) { this.clinicianNote = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final PatientQueue q = new PatientQueue();
        public Builder triageAssessment(TriageAssessment v) { q.triageAssessment = v; return this; }
        public Builder patient(User v) { q.patient = v; return this; }
        public Builder urgencyLevel(TriageAssessment.UrgencyLevel v) { q.urgencyLevel = v; return this; }
        public Builder position(Integer v) { q.position = v; return this; }
        public PatientQueue build() { return q; }
    }
}
