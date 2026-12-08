package com.medicore.dto.response;

import com.medicore.entity.PatientProfile;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PatientProfileResponse {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private PatientProfile.Gender gender;
    private String bloodType;
    private String address;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String allergies;
    private String currentMedications;
    private String medicalHistory;
    private LocalDateTime createdAt;
}
