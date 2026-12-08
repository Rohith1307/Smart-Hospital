package com.medicore.dto.request;

import com.medicore.entity.PatientProfile;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdatePatientProfileRequest {

    @Size(max = 100)
    private String fullName;

    @Size(max = 20)
    private String phone;

    private LocalDate dateOfBirth;
    private PatientProfile.Gender gender;

    @Size(max = 10)
    private String bloodType;

    @Size(max = 500)
    private String address;

    @Size(max = 100)
    private String emergencyContactName;

    @Size(max = 20)
    private String emergencyContactPhone;

    private String allergies;
    private String currentMedications;
    private String medicalHistory;
}
