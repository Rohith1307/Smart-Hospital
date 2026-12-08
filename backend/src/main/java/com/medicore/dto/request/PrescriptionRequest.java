package com.medicore.dto.request;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
public class PrescriptionRequest {
    @NotNull private Long patientId;
    @NotBlank private String medicationName;
    private String dosage, frequency, duration, instructions, notes;
    @NotNull private LocalDate prescribedDate;
    private LocalDate expiryDate;
    public Long getPatientId(){return patientId;} public void setPatientId(Long v){this.patientId=v;}
    public String getMedicationName(){return medicationName;} public void setMedicationName(String v){this.medicationName=v;}
    public String getDosage(){return dosage;} public void setDosage(String v){this.dosage=v;}
    public String getFrequency(){return frequency;} public void setFrequency(String v){this.frequency=v;}
    public String getDuration(){return duration;} public void setDuration(String v){this.duration=v;}
    public String getInstructions(){return instructions;} public void setInstructions(String v){this.instructions=v;}
    public String getNotes(){return notes;} public void setNotes(String v){this.notes=v;}
    public LocalDate getPrescribedDate(){return prescribedDate;} public void setPrescribedDate(LocalDate v){this.prescribedDate=v;}
    public LocalDate getExpiryDate(){return expiryDate;} public void setExpiryDate(LocalDate v){this.expiryDate=v;}
}
