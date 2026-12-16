package com.medicore.dto.request;

import jakarta.validation.constraints.NotBlank;

public class UpdateAvatarRequest {
    @NotBlank private String imageDataUrl;
    public String getImageDataUrl() { return imageDataUrl; }
    public void setImageDataUrl(String imageDataUrl) { this.imageDataUrl = imageDataUrl; }
}
