package com.medicore.dto.response;

import com.medicore.entity.Prescription;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PrescriptionResponse {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String medicationName;
    private String dosage;
    private String frequency;
    private String duration;
    private String instructions;
    private LocalDate prescribedDate;
    private LocalDate expiryDate;
    private Prescription.PrescriptionStatus status;
    private String notes;
    private LocalDateTime createdAt;
}
