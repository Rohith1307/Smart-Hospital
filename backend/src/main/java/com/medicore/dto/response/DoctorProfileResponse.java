package com.medicore.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DoctorProfileResponse {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private String specialty;
    private String licenseNumber;
    private String department;
    private String qualifications;
    private String bio;
    private Boolean available;
    private LocalDateTime createdAt;
}
