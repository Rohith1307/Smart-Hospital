package com.medicore.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class TriageRequest {

    @NotBlank(message = "Primary symptom is required")
    @Size(max = 200)
    private String primarySymptom;

    @Size(max = 2000)
    private String symptomDescription;

    @Size(max = 100)
    private String symptomDuration;

    @NotNull(message = "Severity score is required")
    @Min(value = 1,  message = "Severity must be between 1 and 10")
    @Max(value = 10, message = "Severity must be between 1 and 10")
    private Integer severityScore;

    // Vitals (optional — patient-reported)
    @DecimalMin(value = "30.0") @DecimalMax(value = "45.0")
    private Double temperature;

    @Min(20) @Max(300)
    private Integer heartRate;

    @Pattern(regexp = "^\\d{2,3}/\\d{2,3}$", message = "Format: 120/80")
    private String bloodPressure;

    @Min(50) @Max(100)
    private Integer oxygenSaturation;

    @Min(1) @Max(100)
    private Integer respiratoryRate;

    @Min(0) @Max(150)
    private Integer age;

    @Size(max = 2000)
    private String relevantHistory;

    @Size(max = 1000)
    private String allergies;

    @Size(max = 1000)
    private String currentMedications;
}
