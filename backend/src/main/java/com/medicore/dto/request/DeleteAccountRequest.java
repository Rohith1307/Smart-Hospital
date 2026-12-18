package com.medicore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DeleteAccountRequest(
        @NotBlank String reason,
        @Size(max = 500) String otherReason,
        @NotBlank String password) {}
