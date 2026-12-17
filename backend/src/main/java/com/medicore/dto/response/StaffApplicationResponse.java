package com.medicore.dto.response;

public record StaffApplicationResponse(Long id, String fullName, String email, String role,
                                       String professionalId, String department, String specialtyOrWard) {}
