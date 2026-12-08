package com.medicore.dto.response;
import java.time.LocalDateTime;
public class ConsultationNoteResponse {
    private Long id,patientId,doctorId,appointmentId; private String patientName,doctorName,subjective,objective,assessment,plan,diagnosis,followUpInstructions;
    private Boolean isPrivate; private LocalDateTime createdAt,updatedAt;
    public ConsultationNoteResponse(){}
    public static Builder builder(){return new Builder();}
    public static class Builder{
        private final ConsultationNoteResponse r=new ConsultationNoteResponse();
        public Builder id(Long v){r.id=v;return this;} public Builder patientId(Long v){r.patientId=v;return this;}
        public Builder patientName(String v){r.patientName=v;return this;} public Builder doctorId(Long v){r.doctorId=v;return this;}
        public Builder doctorName(String v){r.doctorName=v;return this;} public Builder appointmentId(Long v){r.appointmentId=v;return this;}
        public Builder subjective(String v){r.subjective=v;return this;} public Builder objective(String v){r.objective=v;return this;}
        public Builder assessment(String v){r.assessment=v;return this;} public Builder plan(String v){r.plan=v;return this;}
        public Builder diagnosis(String v){r.diagnosis=v;return this;} public Builder followUpInstructions(String v){r.followUpInstructions=v;return this;}
        public Builder isPrivate(Boolean v){r.isPrivate=v;return this;} public Builder createdAt(LocalDateTime v){r.createdAt=v;return this;}
        public Builder updatedAt(LocalDateTime v){r.updatedAt=v;return this;} public ConsultationNoteResponse build(){return r;}
    }
    public Long getId(){return id;} public Long getPatientId(){return patientId;} public String getPatientName(){return patientName;}
    public Long getDoctorId(){return doctorId;} public String getDoctorName(){return doctorName;} public Long getAppointmentId(){return appointmentId;}
    public String getSubjective(){return subjective;} public String getObjective(){return objective;} public String getAssessment(){return assessment;}
    public String getPlan(){return plan;} public String getDiagnosis(){return diagnosis;} public String getFollowUpInstructions(){return followUpInstructions;}
    public Boolean getIsPrivate(){return isPrivate;} public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
