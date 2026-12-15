package com.medicore.dto.request;
import com.medicore.entity.PatientProfile;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
public class UpdatePatientProfileRequest {
    @Size(max=100) @Pattern(regexp="(?s).*\\S.*\\S.*", message="Enter a full name with at least two characters")
    private String fullName;
    @Pattern(regexp="^$|^[+]?[0-9]{7,15}$", message="Invalid phone number")
    private String phone;
    @Size(max=10) private String bloodType;
    @Size(max=500) private String address;
    @Size(max=100) private String emergencyContactName;
    @Pattern(regexp="^$|^[+]?[0-9]{7,15}$", message="Invalid emergency contact phone number")
    private String emergencyContactPhone;
    @Size(max=5000) private String allergies, currentMedications, medicalHistory;
    @Past private LocalDate dateOfBirth;
    private PatientProfile.Gender gender;
    public String getFullName(){return fullName;} public void setFullName(String v){this.fullName=v;}
    public String getPhone(){return phone;} public void setPhone(String v){this.phone=v;}
    public LocalDate getDateOfBirth(){return dateOfBirth;} public void setDateOfBirth(LocalDate v){this.dateOfBirth=v;}
    public PatientProfile.Gender getGender(){return gender;} public void setGender(PatientProfile.Gender v){this.gender=v;}
    public String getBloodType(){return bloodType;} public void setBloodType(String v){this.bloodType=v;}
    public String getAddress(){return address;} public void setAddress(String v){this.address=v;}
    public String getEmergencyContactName(){return emergencyContactName;} public void setEmergencyContactName(String v){this.emergencyContactName=v;}
    public String getEmergencyContactPhone(){return emergencyContactPhone;} public void setEmergencyContactPhone(String v){this.emergencyContactPhone=v;}
    public String getAllergies(){return allergies;} public void setAllergies(String v){this.allergies=v;}
    public String getCurrentMedications(){return currentMedications;} public void setCurrentMedications(String v){this.currentMedications=v;}
    public String getMedicalHistory(){return medicalHistory;} public void setMedicalHistory(String v){this.medicalHistory=v;}
}
