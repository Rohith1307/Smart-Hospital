package com.medicore.dto.response;
import com.medicore.entity.PatientQueue; import com.medicore.entity.TriageAssessment;
import java.time.LocalDateTime;
public class QueueResponse {
    private Long id,patientId,triageId,assignedDoctorId,assignedNurseId; private String patientName,primarySymptom,symptomDescription,recommendedSpecialty,assignedDoctorName,assignedNurseName,clinicianNote,bloodPressure;
    private Integer patientAge,riskScore,heartRate,oxygenSaturation; private Double temperature;
    private TriageAssessment.UrgencyLevel urgencyLevel; private PatientQueue.QueueStatus status; private Integer position; private Long waitingMinutes;
    private LocalDateTime createdAt,calledAt,startedAt,nursingCompletedAt;
    public QueueResponse(){}
    public static Builder builder(){return new Builder();}
    public static class Builder{
        private final QueueResponse r=new QueueResponse();
        public Builder id(Long v){r.id=v;return this;} public Builder patientId(Long v){r.patientId=v;return this;}
        public Builder patientName(String v){r.patientName=v;return this;} public Builder patientAge(Integer v){r.patientAge=v;return this;}
        public Builder triageId(Long v){r.triageId=v;return this;} public Builder primarySymptom(String v){r.primarySymptom=v;return this;}
        public Builder symptomDescription(String v){r.symptomDescription=v;return this;} public Builder urgencyLevel(TriageAssessment.UrgencyLevel v){r.urgencyLevel=v;return this;}
        public Builder riskScore(Integer v){r.riskScore=v;return this;} public Builder recommendedSpecialty(String v){r.recommendedSpecialty=v;return this;}
        public Builder status(PatientQueue.QueueStatus v){r.status=v;return this;} public Builder position(Integer v){r.position=v;return this;}
        public Builder assignedDoctorId(Long v){r.assignedDoctorId=v;return this;} public Builder assignedDoctorName(String v){r.assignedDoctorName=v;return this;}
        public Builder assignedNurseId(Long v){r.assignedNurseId=v;return this;} public Builder assignedNurseName(String v){r.assignedNurseName=v;return this;}
        public Builder clinicianNote(String v){r.clinicianNote=v;return this;} public Builder temperature(Double v){r.temperature=v;return this;}
        public Builder heartRate(Integer v){r.heartRate=v;return this;} public Builder bloodPressure(String v){r.bloodPressure=v;return this;}
        public Builder oxygenSaturation(Integer v){r.oxygenSaturation=v;return this;} public Builder createdAt(LocalDateTime v){r.createdAt=v;return this;}
        public Builder calledAt(LocalDateTime v){r.calledAt=v;return this;} public Builder startedAt(LocalDateTime v){r.startedAt=v;return this;}
        public Builder nursingCompletedAt(LocalDateTime v){r.nursingCompletedAt=v;return this;}
        public Builder waitingMinutes(Long v){r.waitingMinutes=v;return this;} public QueueResponse build(){return r;}
    }
    public Long getId(){return id;} public Long getPatientId(){return patientId;} public String getPatientName(){return patientName;}
    public Integer getPatientAge(){return patientAge;} public Long getTriageId(){return triageId;} public String getPrimarySymptom(){return primarySymptom;}
    public String getSymptomDescription(){return symptomDescription;} public TriageAssessment.UrgencyLevel getUrgencyLevel(){return urgencyLevel;}
    public Integer getRiskScore(){return riskScore;} public String getRecommendedSpecialty(){return recommendedSpecialty;}
    public PatientQueue.QueueStatus getStatus(){return status;} public Integer getPosition(){return position;}
    public Long getAssignedDoctorId(){return assignedDoctorId;} public String getAssignedDoctorName(){return assignedDoctorName;}
    public Long getAssignedNurseId(){return assignedNurseId;} public String getAssignedNurseName(){return assignedNurseName;}
    public String getClinicianNote(){return clinicianNote;} public Double getTemperature(){return temperature;}
    public Integer getHeartRate(){return heartRate;} public String getBloodPressure(){return bloodPressure;}
    public Integer getOxygenSaturation(){return oxygenSaturation;} public LocalDateTime getCreatedAt(){return createdAt;}
    public LocalDateTime getCalledAt(){return calledAt;} public LocalDateTime getStartedAt(){return startedAt;} public Long getWaitingMinutes(){return waitingMinutes;}
    public LocalDateTime getNursingCompletedAt(){return nursingCompletedAt;}
}
