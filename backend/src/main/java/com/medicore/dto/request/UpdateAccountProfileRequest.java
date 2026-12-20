package com.medicore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateAccountProfileRequest(
        @NotBlank @Size(min = 2, max = 100) String fullName,
        @Pattern(regexp = "^$|^[+]?[0-9]{7,15}$", message = "Invalid phone number") String phone
) {}
