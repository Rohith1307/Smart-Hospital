package com.medicore.dto.request;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
public class VitalSignsRequest {
    @NotNull private Long patientId;
    @DecimalMin("30.0") @DecimalMax("45.0") private Double temperature;
    @Min(20) @Max(300) private Integer heartRate;
    @Pattern(regexp="^$|^\\d{2,3}/\\d{2,3}$", message="Enter blood pressure in systolic/diastolic format, for example 120/80") private String bloodPressure;
    @Min(50) @Max(100) private Integer oxygenSaturation;
    @Min(1) @Max(100) private Integer respiratoryRate;
    @DecimalMin("1.0") @DecimalMax("500.0") private Double weight;
    @DecimalMin("30.0") @DecimalMax("300.0") private Double height;
    private String notes, source;
    private LocalDateTime recordedAt;
    public Long getPatientId(){return patientId;} public void setPatientId(Long v){this.patientId=v;}
    public Double getTemperature(){return temperature;} public void setTemperature(Double v){this.temperature=v;}
    public Integer getHeartRate(){return heartRate;} public void setHeartRate(Integer v){this.heartRate=v;}
    public String getBloodPressure(){return bloodPressure;} public void setBloodPressure(String v){this.bloodPressure=v;}
    public Integer getOxygenSaturation(){return oxygenSaturation;} public void setOxygenSaturation(Integer v){this.oxygenSaturation=v;}
    public Integer getRespiratoryRate(){return respiratoryRate;} public void setRespiratoryRate(Integer v){this.respiratoryRate=v;}
    public Double getWeight(){return weight;} public void setWeight(Double v){this.weight=v;}
    public Double getHeight(){return height;} public void setHeight(Double v){this.height=v;}
    public String getNotes(){return notes;} public void setNotes(String v){this.notes=v;}
    public String getSource(){return source;} public void setSource(String v){this.source=v;}
    public LocalDateTime getRecordedAt(){return recordedAt;} public void setRecordedAt(LocalDateTime v){this.recordedAt=v;}
}
