package com.medicore.dto.response;
import com.medicore.entity.TriageAssessment;
import java.time.LocalDateTime; import java.util.List;
public class TriageResponse {
    private Long id,patientId; private String patientName,primarySymptom,symptomDescription,symptomDuration,bloodPressure,scoreType,recommendedSpecialty,recommendedAction,clinicianOverrideNote,reviewedByName;
    private Integer severityScore,heartRate,oxygenSaturation,respiratoryRate,riskScore,age;
    private Double temperature;
    private TriageAssessment.UrgencyLevel urgencyLevel; private TriageAssessment.AssessmentStatus status;
    private Boolean requiresHumanReview; private String modelVersion;
    private List<String> riskFactors;
    private LocalDateTime createdAt,reviewedAt;
    private final String disclaimer="This assessment is a decision-support tool for qualified clinical staff. It does not constitute a medical diagnosis. If you believe you are experiencing a medical emergency, contact emergency services immediately.";
    public TriageResponse(){}
    public static Builder builder(){return new Builder();}
    public static class Builder{
        private final TriageResponse r=new TriageResponse();
        public Builder id(Long v){r.id=v;return this;} public Builder patientId(Long v){r.patientId=v;return this;}
        public Builder patientName(String v){r.patientName=v;return this;} public Builder primarySymptom(String v){r.primarySymptom=v;return this;}
        public Builder symptomDescription(String v){r.symptomDescription=v;return this;} public Builder symptomDuration(String v){r.symptomDuration=v;return this;}
        public Builder severityScore(Integer v){r.severityScore=v;return this;} public Builder age(Integer v){r.age=v;return this;}
        public Builder temperature(Double v){r.temperature=v;return this;} public Builder heartRate(Integer v){r.heartRate=v;return this;}
        public Builder bloodPressure(String v){r.bloodPressure=v;return this;} public Builder oxygenSaturation(Integer v){r.oxygenSaturation=v;return this;}
        public Builder respiratoryRate(Integer v){r.respiratoryRate=v;return this;} public Builder urgencyLevel(TriageAssessment.UrgencyLevel v){r.urgencyLevel=v;return this;}
        public Builder riskScore(Integer v){r.riskScore=v;return this;} public Builder scoreType(String v){r.scoreType=v;return this;}
        public Builder recommendedSpecialty(String v){r.recommendedSpecialty=v;return this;} public Builder riskFactors(List<String> v){r.riskFactors=v;return this;}
        public Builder recommendedAction(String v){r.recommendedAction=v;return this;} public Builder requiresHumanReview(Boolean v){r.requiresHumanReview=v;return this;}
        public Builder modelVersion(String v){r.modelVersion=v;return this;} public Builder status(TriageAssessment.AssessmentStatus v){r.status=v;return this;}
        public Builder clinicianOverrideNote(String v){r.clinicianOverrideNote=v;return this;} public Builder reviewedByName(String v){r.reviewedByName=v;return this;}
        public Builder createdAt(LocalDateTime v){r.createdAt=v;return this;} public Builder reviewedAt(LocalDateTime v){r.reviewedAt=v;return this;}
        public TriageResponse build(){return r;}
    }
    public Long getId(){return id;} public Long getPatientId(){return patientId;} public String getPatientName(){return patientName;}
    public String getPrimarySymptom(){return primarySymptom;} public String getSymptomDescription(){return symptomDescription;}
    public String getSymptomDuration(){return symptomDuration;} public Integer getSeverityScore(){return severityScore;}
    public Integer getAge(){return age;} public Double getTemperature(){return temperature;} public Integer getHeartRate(){return heartRate;}
    public String getBloodPressure(){return bloodPressure;} public Integer getOxygenSaturation(){return oxygenSaturation;}
    public Integer getRespiratoryRate(){return respiratoryRate;} public TriageAssessment.UrgencyLevel getUrgencyLevel(){return urgencyLevel;}
    public Integer getRiskScore(){return riskScore;} public String getScoreType(){return scoreType;}
    public String getRecommendedSpecialty(){return recommendedSpecialty;} public List<String> getRiskFactors(){return riskFactors;}
    public String getRecommendedAction(){return recommendedAction;} public Boolean getRequiresHumanReview(){return requiresHumanReview;}
    public String getModelVersion(){return modelVersion;} public TriageAssessment.AssessmentStatus getStatus(){return status;}
    public String getClinicianOverrideNote(){return clinicianOverrideNote;} public String getReviewedByName(){return reviewedByName;}
    public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getReviewedAt(){return reviewedAt;}
    public String getDisclaimer(){return disclaimer;}
}
