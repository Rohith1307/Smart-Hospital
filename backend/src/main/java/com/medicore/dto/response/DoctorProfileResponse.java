package com.medicore.dto.response;
import java.time.LocalDateTime;
public class DoctorProfileResponse {
    private Long id,userId; private String fullName,email,phone,specialty,licenseNumber,department,qualifications,bio; private Boolean available; private LocalDateTime createdAt;
    public DoctorProfileResponse(){}
    public static Builder builder(){return new Builder();}
    public static class Builder{
        private final DoctorProfileResponse r=new DoctorProfileResponse();
        public Builder id(Long v){r.id=v;return this;} public Builder userId(Long v){r.userId=v;return this;}
        public Builder fullName(String v){r.fullName=v;return this;} public Builder email(String v){r.email=v;return this;}
        public Builder phone(String v){r.phone=v;return this;} public Builder specialty(String v){r.specialty=v;return this;}
        public Builder licenseNumber(String v){r.licenseNumber=v;return this;} public Builder department(String v){r.department=v;return this;}
        public Builder qualifications(String v){r.qualifications=v;return this;} public Builder bio(String v){r.bio=v;return this;}
        public Builder available(Boolean v){r.available=v;return this;} public Builder createdAt(LocalDateTime v){r.createdAt=v;return this;}
        public DoctorProfileResponse build(){return r;}
    }
    public Long getId(){return id;} public Long getUserId(){return userId;} public String getFullName(){return fullName;}
    public String getEmail(){return email;} public String getPhone(){return phone;} public String getSpecialty(){return specialty;}
    public String getLicenseNumber(){return licenseNumber;} public String getDepartment(){return department;}
    public String getQualifications(){return qualifications;} public String getBio(){return bio;}
    public Boolean getAvailable(){return available;} public LocalDateTime getCreatedAt(){return createdAt;}
}
