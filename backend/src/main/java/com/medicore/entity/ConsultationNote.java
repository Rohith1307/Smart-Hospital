package com.medicore.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "consultation_notes", indexes = {
        @Index(name = "idx_consult_patient", columnList = "patient_id"),
        @Index(name = "idx_consult_doctor",  columnList = "doctor_id")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ConsultationNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @Column(nullable = false, columnDefinition = "TEXT")
    private String subjective;   // patient-reported symptoms / history

    @Column(columnDefinition = "TEXT")
    private String objective;    // examination findings

    @Column(columnDefinition = "TEXT")
    private String assessment;   // clinical interpretation

    @Column(columnDefinition = "TEXT")
    private String plan;         // treatment plan

    @Column(columnDefinition = "TEXT")
    private String diagnosis;

    @Column(columnDefinition = "TEXT")
    private String followUpInstructions;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isPrivate = false;  // doctor-only vs. visible to patient

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
