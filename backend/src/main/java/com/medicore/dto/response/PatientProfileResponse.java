package com.medicore.dto.response;
import com.medicore.entity.PatientProfile;
import java.time.LocalDate; import java.time.LocalDateTime;
public class PatientProfileResponse {
    private Long id,userId; private String fullName,email,phone,bloodType,address,emergencyContactName,emergencyContactPhone,allergies,currentMedications,medicalHistory;
    private LocalDate dateOfBirth; private PatientProfile.Gender gender; private LocalDateTime createdAt;
    public PatientProfileResponse(){}
    public static Builder builder(){return new Builder();}
    public static class Builder{
        private final PatientProfileResponse r=new PatientProfileResponse();
        public Builder id(Long v){r.id=v;return this;} public Builder userId(Long v){r.userId=v;return this;}
        public Builder fullName(String v){r.fullName=v;return this;} public Builder email(String v){r.email=v;return this;}
        public Builder phone(String v){r.phone=v;return this;} public Builder dateOfBirth(LocalDate v){r.dateOfBirth=v;return this;}
        public Builder gender(PatientProfile.Gender v){r.gender=v;return this;} public Builder bloodType(String v){r.bloodType=v;return this;}
        public Builder address(String v){r.address=v;return this;} public Builder emergencyContactName(String v){r.emergencyContactName=v;return this;}
        public Builder emergencyContactPhone(String v){r.emergencyContactPhone=v;return this;} public Builder allergies(String v){r.allergies=v;return this;}
        public Builder currentMedications(String v){r.currentMedications=v;return this;} public Builder medicalHistory(String v){r.medicalHistory=v;return this;}
        public Builder createdAt(LocalDateTime v){r.createdAt=v;return this;} public PatientProfileResponse build(){return r;}
    }
    public Long getId(){return id;} public Long getUserId(){return userId;} public String getFullName(){return fullName;}
    public String getEmail(){return email;} public String getPhone(){return phone;} public LocalDate getDateOfBirth(){return dateOfBirth;}
    public PatientProfile.Gender getGender(){return gender;} public String getBloodType(){return bloodType;}
    public String getAddress(){return address;} public String getEmergencyContactName(){return emergencyContactName;}
    public String getEmergencyContactPhone(){return emergencyContactPhone;} public String getAllergies(){return allergies;}
    public String getCurrentMedications(){return currentMedications;} public String getMedicalHistory(){return medicalHistory;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
