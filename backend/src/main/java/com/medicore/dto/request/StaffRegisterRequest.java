package com.medicore.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StaffRegisterRequest(
        @NotBlank @Size(min = 2, max = 100) String fullName,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Pattern(regexp = "^[A-Za-z](?=[A-Za-z0-9@]*@)[A-Za-z0-9@]{6,99}$",
                message = "Password must start with a letter, contain @, and be at least 7 characters") String password,
        @Pattern(regexp = "^[+]?[0-9]{7,15}$", message = "Invalid phone number") String phone,
        @NotBlank @Pattern(regexp = "DOCTOR|NURSE") String role,
        @NotBlank @Size(max = 50) String professionalId,
        @NotBlank @Size(max = 100) String department,
        @NotBlank @Size(max = 100) String specialtyOrWard
) {}
