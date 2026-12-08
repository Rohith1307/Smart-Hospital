package com.medicore.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AppointmentRequest {

    private Long doctorId;

    @NotNull(message = "Appointment date and time are required")
    @Future(message = "Appointment must be scheduled in the future")
    private LocalDateTime appointmentDateTime;

    @Size(max = 100)
    private String specialty;

    @Size(max = 200)
    private String reason;
}
