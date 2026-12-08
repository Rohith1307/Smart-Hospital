package com.medicore.dto.request;
import com.medicore.entity.PatientQueue;
import jakarta.validation.constraints.NotNull;
public class QueueStatusUpdateRequest {
    @NotNull private PatientQueue.QueueStatus status;
    private String clinicianNote;
    private Long assignedDoctorId;
    public PatientQueue.QueueStatus getStatus(){return status;} public void setStatus(PatientQueue.QueueStatus v){this.status=v;}
    public String getClinicianNote(){return clinicianNote;} public void setClinicianNote(String v){this.clinicianNote=v;}
    public Long getAssignedDoctorId(){return assignedDoctorId;} public void setAssignedDoctorId(Long v){this.assignedDoctorId=v;}
}
