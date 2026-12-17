package com.medicore.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record DoctorAppointmentRequest(@NotNull Long patientId,
                                       @NotNull @Future LocalDateTime appointmentDateTime,
                                       @Size(max = 100) String specialty,
                                       @Size(max = 200) String reason) {}
