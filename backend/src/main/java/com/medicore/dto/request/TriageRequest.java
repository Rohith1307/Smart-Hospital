package com.medicore.dto.request;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
public class TriageRequest {
    @NotBlank @Size(max=200) private String primarySymptom;
    @Size(max=2000) private String symptomDescription;
    @Size(max=100) private String symptomDuration;
    @NotNull @Min(1) @Max(10) private Integer severityScore;
    @DecimalMin("30.0") @DecimalMax("45.0") private Double temperature;
    @Min(20) @Max(300) private Integer heartRate;
    @Pattern(regexp="^$|^\\d{2,3}/\\d{2,3}$", message="Use blood pressure format 120/80")
    private String bloodPressure;
    @Min(50) @Max(100) private Integer oxygenSaturation;
    @Min(1) @Max(100) private Integer respiratoryRate;
    @NotNull @Min(0) @Max(150) private Integer age;
    @Size(max=2000) private String relevantHistory;
    @Size(max=1000) private String allergies, currentMedications;
    public String getPrimarySymptom(){return primarySymptom;} public void setPrimarySymptom(String v){this.primarySymptom=v;}
    public String getSymptomDescription(){return symptomDescription;} public void setSymptomDescription(String v){this.symptomDescription=v;}
    public String getSymptomDuration(){return symptomDuration;} public void setSymptomDuration(String v){this.symptomDuration=v;}
    public Integer getSeverityScore(){return severityScore;} public void setSeverityScore(Integer v){this.severityScore=v;}
    public Double getTemperature(){return temperature;} public void setTemperature(Double v){this.temperature=v;}
    public Integer getHeartRate(){return heartRate;} public void setHeartRate(Integer v){this.heartRate=v;}
    public String getBloodPressure(){return bloodPressure;} public void setBloodPressure(String v){this.bloodPressure=v;}
    @JsonIgnore
    @AssertTrue(message="Blood pressure values are outside the supported range")
    public boolean isBloodPressurePlausible(){
        if (bloodPressure == null || bloodPressure.isBlank()) return true;
        String[] parts = bloodPressure.split("/");
        if (parts.length != 2) return false;
        try {
            int systolic = Integer.parseInt(parts[0]);
            int diastolic = Integer.parseInt(parts[1]);
            return systolic >= 40 && systolic <= 300 && diastolic >= 20 && diastolic <= 200;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
    public Integer getOxygenSaturation(){return oxygenSaturation;} public void setOxygenSaturation(Integer v){this.oxygenSaturation=v;}
    public Integer getRespiratoryRate(){return respiratoryRate;} public void setRespiratoryRate(Integer v){this.respiratoryRate=v;}
    public Integer getAge(){return age;} public void setAge(Integer v){this.age=v;}
    public String getRelevantHistory(){return relevantHistory;} public void setRelevantHistory(String v){this.relevantHistory=v;}
    public String getAllergies(){return allergies;} public void setAllergies(String v){this.allergies=v;}
    public String getCurrentMedications(){return currentMedications;} public void setCurrentMedications(String v){this.currentMedications=v;}
}
