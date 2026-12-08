package com.medicore.dto.response;

import com.medicore.entity.Appointment;
import lombok.*;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AppointmentResponse {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String doctorSpecialty;
    private LocalDateTime appointmentDateTime;
    private String specialty;
    private String reason;
    private Appointment.AppointmentStatus status;
    private String notes;
    private LocalDateTime createdAt;
}
