package com.medicore.dto.request;

import com.medicore.entity.PatientQueue;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QueueStatusUpdateRequest {

    @NotNull(message = "New status is required")
    private PatientQueue.QueueStatus status;

    private String clinicianNote;
    private Long assignedDoctorId;
}
