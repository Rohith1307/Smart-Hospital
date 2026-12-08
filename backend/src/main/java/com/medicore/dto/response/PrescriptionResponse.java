package com.medicore.dto.response;
import com.medicore.entity.Prescription;
import java.time.LocalDate; import java.time.LocalDateTime;
public class PrescriptionResponse {
    private Long id,patientId,doctorId; private String patientName,doctorName,medicationName,dosage,frequency,duration,instructions,notes;
    private LocalDate prescribedDate,expiryDate; private Prescription.PrescriptionStatus status; private LocalDateTime createdAt;
    public PrescriptionResponse(){}
    public static Builder builder(){return new Builder();}
    public static class Builder{
        private final PrescriptionResponse r=new PrescriptionResponse();
        public Builder id(Long v){r.id=v;return this;} public Builder patientId(Long v){r.patientId=v;return this;}
        public Builder patientName(String v){r.patientName=v;return this;} public Builder doctorId(Long v){r.doctorId=v;return this;}
        public Builder doctorName(String v){r.doctorName=v;return this;} public Builder medicationName(String v){r.medicationName=v;return this;}
        public Builder dosage(String v){r.dosage=v;return this;} public Builder frequency(String v){r.frequency=v;return this;}
        public Builder duration(String v){r.duration=v;return this;} public Builder instructions(String v){r.instructions=v;return this;}
        public Builder prescribedDate(LocalDate v){r.prescribedDate=v;return this;} public Builder expiryDate(LocalDate v){r.expiryDate=v;return this;}
        public Builder status(Prescription.PrescriptionStatus v){r.status=v;return this;} public Builder notes(String v){r.notes=v;return this;}
        public Builder createdAt(LocalDateTime v){r.createdAt=v;return this;} public PrescriptionResponse build(){return r;}
    }
    public Long getId(){return id;} public Long getPatientId(){return patientId;} public String getPatientName(){return patientName;}
    public Long getDoctorId(){return doctorId;} public String getDoctorName(){return doctorName;} public String getMedicationName(){return medicationName;}
    public String getDosage(){return dosage;} public String getFrequency(){return frequency;} public String getDuration(){return duration;}
    public String getInstructions(){return instructions;} public LocalDate getPrescribedDate(){return prescribedDate;}
    public LocalDate getExpiryDate(){return expiryDate;} public Prescription.PrescriptionStatus getStatus(){return status;}
    public String getNotes(){return notes;} public LocalDateTime getCreatedAt(){return createdAt;}
}
