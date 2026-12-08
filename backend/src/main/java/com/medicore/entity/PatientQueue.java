package com.medicore.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "patient_queue", indexes = {
        @Index(name = "idx_queue_status",   columnList = "status"),
        @Index(name = "idx_queue_urgency",  columnList = "urgencyLevel"),
        @Index(name = "idx_queue_patient",  columnList = "patient_id")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PatientQueue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private TriageAssessment.UrgencyLevel urgencyLevel;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    @Builder.Default
    private QueueStatus status = QueueStatus.WAITING;

    @Column(nullable = false)
    private Integer position;

    private LocalDateTime calledAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    @Column(columnDefinition = "TEXT")
    private String clinicianNote;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum QueueStatus {
        WAITING, CALLED, IN_PROGRESS, COMPLETED, CANCELLED, ON_HOLD
    }
}
