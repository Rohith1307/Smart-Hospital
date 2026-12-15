package com.medicore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class IntakeGuideRequest {
    @NotBlank @Size(max=200)
    private String primarySymptom;

    public String getPrimarySymptom() { return primarySymptom; }
    public void setPrimarySymptom(String primarySymptom) { this.primarySymptom = primarySymptom; }
}
