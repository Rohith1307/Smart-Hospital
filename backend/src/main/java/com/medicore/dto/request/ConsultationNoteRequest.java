package com.medicore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConsultationNoteRequest {

    @NotNull(message = "Patient ID is required")
    private Long patientId;

    private Long appointmentId;

    @NotBlank(message = "Subjective (patient history) is required")
    private String subjective;

    private String objective;
    private String assessment;
    private String plan;
    private String diagnosis;
    private String followUpInstructions;
    private Boolean isPrivate = false;
}
