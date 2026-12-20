package com.medicore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ChangePasswordRequest(
        @NotBlank String currentPassword,
        @NotBlank @Pattern(regexp = "^[A-Za-z](?=[A-Za-z0-9@]*@)[A-Za-z0-9@]{6,99}$",
                message = "Password must start with a letter, contain @, use only letters, numbers or @, and be at least 7 characters")
        String newPassword
) {}
