package com.medicore.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VitalSignsRequest {

    @NotNull(message = "Patient ID is required")
    private Long patientId;

    @DecimalMin(value = "30.0", message = "Temperature must be at least 30°C")
    @DecimalMax(value = "45.0", message = "Temperature must not exceed 45°C")
    private Double temperature;

    @Min(value = 20, message = "Heart rate must be at least 20 bpm")
    @Max(value = 300, message = "Heart rate must not exceed 300 bpm")
    private Integer heartRate;

    @Pattern(regexp = "^\\d{2,3}/\\d{2,3}$", message = "Blood pressure must be in format 120/80")
    private String bloodPressure;

    @Min(value = 50, message = "SpO2 must be at least 50%")
    @Max(value = 100, message = "SpO2 cannot exceed 100%")
    private Integer oxygenSaturation;

    @Min(value = 1,  message = "Respiratory rate must be at least 1")
    @Max(value = 100, message = "Respiratory rate must not exceed 100")
    private Integer respiratoryRate;

    @DecimalMin(value = "1.0",   message = "Weight must be at least 1 kg")
    @DecimalMax(value = "500.0", message = "Weight must not exceed 500 kg")
    private Double weight;

    @DecimalMin(value = "30.0",   message = "Height must be at least 30 cm")
    @DecimalMax(value = "300.0",  message = "Height must not exceed 300 cm")
    private Double height;

    private String notes;
    private String source;    // PATIENT_REPORTED | STAFF_RECORDED
    private LocalDateTime recordedAt;
}
