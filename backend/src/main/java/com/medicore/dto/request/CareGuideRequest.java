package com.medicore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CareGuideRequest {
    @NotBlank @Size(max = 1000) private String message;
    private boolean allowOnline;
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public boolean isAllowOnline() { return allowOnline; }
    public void setAllowOnline(boolean allowOnline) { this.allowOnline = allowOnline; }
}
