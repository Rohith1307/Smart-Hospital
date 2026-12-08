package com.medicore.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "vital_signs", indexes = {
        @Index(name = "idx_vitals_patient", columnList = "patient_id"),
        @Index(name = "idx_vitals_recorded", columnList = "recordedAt")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VitalSigns {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by")
    private User recordedBy;

    // Vitals
    private Double temperature;          // °C
    private Integer heartRate;           // bpm
    private String  bloodPressure;       // e.g. "120/80"
    private Integer oxygenSaturation;    // SpO2 %
    private Integer respiratoryRate;     // breaths/min
    private Double  weight;              // kg
    private Double  height;              // cm
    private Double  bmi;

    @Column(length = 50)
    private String source; // PATIENT_REPORTED or STAFF_RECORDED

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false)
    private LocalDateTime recordedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
