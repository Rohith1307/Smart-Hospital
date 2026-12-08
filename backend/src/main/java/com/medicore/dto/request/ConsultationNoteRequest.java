package com.medicore.dto.request;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
public class ConsultationNoteRequest {
    @NotNull private Long patientId;
    private Long appointmentId;
    @NotBlank private String subjective;
    private String objective, assessment, plan, diagnosis, followUpInstructions;
    private Boolean isPrivate = false;
    public Long getPatientId(){return patientId;} public void setPatientId(Long v){this.patientId=v;}
    public Long getAppointmentId(){return appointmentId;} public void setAppointmentId(Long v){this.appointmentId=v;}
    public String getSubjective(){return subjective;} public void setSubjective(String v){this.subjective=v;}
    public String getObjective(){return objective;} public void setObjective(String v){this.objective=v;}
    public String getAssessment(){return assessment;} public void setAssessment(String v){this.assessment=v;}
    public String getPlan(){return plan;} public void setPlan(String v){this.plan=v;}
    public String getDiagnosis(){return diagnosis;} public void setDiagnosis(String v){this.diagnosis=v;}
    public String getFollowUpInstructions(){return followUpInstructions;} public void setFollowUpInstructions(String v){this.followUpInstructions=v;}
    public Boolean getIsPrivate(){return isPrivate;} public void setIsPrivate(Boolean v){this.isPrivate=v;}
}
