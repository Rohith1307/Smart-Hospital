package com.medicore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PrescriptionRequest {

    @NotNull
    private Long patientId;

    @NotBlank(message = "Medication name is required")
    private String medicationName;

    private String dosage;
    private String frequency;
    private String duration;
    private String instructions;

    @NotNull(message = "Prescribed date is required")
    private LocalDate prescribedDate;

    private LocalDate expiryDate;
    private String notes;
}
