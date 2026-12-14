package com.medicore.repository;
import com.medicore.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientIdOrderByAppointmentDateTimeDesc(Long patientId);
    List<Appointment> findByDoctorIdOrderByAppointmentDateTimeAsc(Long doctorId);
    List<Appointment> findByDoctorIdAndAppointmentDateTimeBetween(Long doctorId, LocalDateTime start, LocalDateTime end);
    List<Appointment> findByPatientIdAndStatus(Long patientId, Appointment.AppointmentStatus status);
    List<Appointment> findByPatientIdInAndAppointmentDateTimeAfterOrderByAppointmentDateTimeAsc(
            List<Long> patientIds, LocalDateTime after);
    long countByDoctorIdAndStatus(Long doctorId, Appointment.AppointmentStatus status);
}
