package com.medicore.dto.response;
import com.medicore.entity.Appointment;
import java.time.LocalDateTime;
public class AppointmentResponse {
    private Long id,patientId,doctorId; private String patientName,doctorName,doctorSpecialty,specialty,reason,notes;
    private LocalDateTime appointmentDateTime,createdAt; private Appointment.AppointmentStatus status;
    public AppointmentResponse(){}
    public static Builder builder(){return new Builder();}
    public static class Builder{
        private final AppointmentResponse r=new AppointmentResponse();
        public Builder id(Long v){r.id=v;return this;} public Builder patientId(Long v){r.patientId=v;return this;}
        public Builder patientName(String v){r.patientName=v;return this;} public Builder doctorId(Long v){r.doctorId=v;return this;}
        public Builder doctorName(String v){r.doctorName=v;return this;} public Builder doctorSpecialty(String v){r.doctorSpecialty=v;return this;}
        public Builder appointmentDateTime(LocalDateTime v){r.appointmentDateTime=v;return this;} public Builder specialty(String v){r.specialty=v;return this;}
        public Builder reason(String v){r.reason=v;return this;} public Builder status(Appointment.AppointmentStatus v){r.status=v;return this;}
        public Builder notes(String v){r.notes=v;return this;} public Builder createdAt(LocalDateTime v){r.createdAt=v;return this;}
        public AppointmentResponse build(){return r;}
    }
    public Long getId(){return id;} public Long getPatientId(){return patientId;} public String getPatientName(){return patientName;}
    public Long getDoctorId(){return doctorId;} public String getDoctorName(){return doctorName;} public String getDoctorSpecialty(){return doctorSpecialty;}
    public LocalDateTime getAppointmentDateTime(){return appointmentDateTime;} public String getSpecialty(){return specialty;}
    public String getReason(){return reason;} public Appointment.AppointmentStatus getStatus(){return status;}
    public String getNotes(){return notes;} public LocalDateTime getCreatedAt(){return createdAt;}
}
