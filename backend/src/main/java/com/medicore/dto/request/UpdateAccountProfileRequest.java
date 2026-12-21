package com.medicore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;

public record UpdateAccountProfileRequest(
        @NotBlank @Size(min = 2, max = 100) String fullName,
        @NotBlank @Email @Size(max = 150)
        @Pattern(regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", message = "Use a valid email address") String email,
        String currentPassword,
        @Pattern(regexp = "^$|^[+]?[0-9]{7,15}$", message = "Invalid phone number") String phone,
        @Past LocalDate dateOfBirth
) {}
