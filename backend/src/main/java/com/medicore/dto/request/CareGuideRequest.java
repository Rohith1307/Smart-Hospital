package com.medicore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;
import java.util.List;

public class CareGuideRequest {
    @NotBlank @Size(max = 1000) private String message;
    private boolean allowOnline;
    @Size(max = 6) private List<@Valid CareGuideTurn> history = List.of();
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public boolean isAllowOnline() { return allowOnline; }
    public void setAllowOnline(boolean allowOnline) { this.allowOnline = allowOnline; }
    public List<CareGuideTurn> getHistory() { return history; }
    public void setHistory(List<CareGuideTurn> history) { this.history = history == null ? List.of() : history; }
    public record CareGuideTurn(@NotBlank @Pattern(regexp = "user|assistant") String role,
                                @NotBlank @Size(max = 500) String content) {}
}
