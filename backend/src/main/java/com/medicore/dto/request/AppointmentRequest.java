package com.medicore.dto.request;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
public class AppointmentRequest {
    @NotNull private Long doctorId;
    @NotNull @Future private LocalDateTime appointmentDateTime;
    private String specialty, reason;
    public Long getDoctorId(){return doctorId;} public void setDoctorId(Long v){this.doctorId=v;}
    public LocalDateTime getAppointmentDateTime(){return appointmentDateTime;} public void setAppointmentDateTime(LocalDateTime v){this.appointmentDateTime=v;}
    public String getSpecialty(){return specialty;} public void setSpecialty(String v){this.specialty=v;}
    public String getReason(){return reason;} public void setReason(String v){this.reason=v;}
}
