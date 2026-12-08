package com.medicore.dto.response;
import java.time.LocalDateTime;
public class VitalSignsResponse {
    private Long id,patientId; private String patientName,recordedByName,bloodPressure,source,notes;
    private Double temperature,weight,height,bmi; private Integer heartRate,oxygenSaturation,respiratoryRate;
    private LocalDateTime recordedAt,createdAt;
    public VitalSignsResponse(){}
    public static Builder builder(){return new Builder();}
    public static class Builder{
        private final VitalSignsResponse r=new VitalSignsResponse();
        public Builder id(Long v){r.id=v;return this;} public Builder patientId(Long v){r.patientId=v;return this;}
        public Builder patientName(String v){r.patientName=v;return this;} public Builder recordedByName(String v){r.recordedByName=v;return this;}
        public Builder temperature(Double v){r.temperature=v;return this;} public Builder heartRate(Integer v){r.heartRate=v;return this;}
        public Builder bloodPressure(String v){r.bloodPressure=v;return this;} public Builder oxygenSaturation(Integer v){r.oxygenSaturation=v;return this;}
        public Builder respiratoryRate(Integer v){r.respiratoryRate=v;return this;} public Builder weight(Double v){r.weight=v;return this;}
        public Builder height(Double v){r.height=v;return this;} public Builder bmi(Double v){r.bmi=v;return this;}
        public Builder source(String v){r.source=v;return this;} public Builder notes(String v){r.notes=v;return this;}
        public Builder recordedAt(LocalDateTime v){r.recordedAt=v;return this;} public Builder createdAt(LocalDateTime v){r.createdAt=v;return this;}
        public VitalSignsResponse build(){return r;}
    }
    public Long getId(){return id;} public Long getPatientId(){return patientId;} public String getPatientName(){return patientName;}
    public String getRecordedByName(){return recordedByName;} public Double getTemperature(){return temperature;}
    public Integer getHeartRate(){return heartRate;} public String getBloodPressure(){return bloodPressure;}
    public Integer getOxygenSaturation(){return oxygenSaturation;} public Integer getRespiratoryRate(){return respiratoryRate;}
    public Double getWeight(){return weight;} public Double getHeight(){return height;} public Double getBmi(){return bmi;}
    public String getSource(){return source;} public String getNotes(){return notes;}
    public LocalDateTime getRecordedAt(){return recordedAt;} public LocalDateTime getCreatedAt(){return createdAt;}
}
