package com.medicore.repository;
import com.medicore.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Appointment a WHERE a.id = :id")
    Optional<Appointment> findByIdForUpdate(@Param("id") Long id);
    List<Appointment> findByPatientIdOrderByAppointmentDateTimeDesc(Long patientId);
    List<Appointment> findByDoctorIdOrderByAppointmentDateTimeAsc(Long doctorId);
    List<Appointment> findByPatientIdAndHiddenFromPatientAtIsNullOrderByAppointmentDateTimeDesc(Long patientId);
    List<Appointment> findByDoctorIdAndHiddenFromDoctorAtIsNullOrderByAppointmentDateTimeAsc(Long doctorId);
    @Modifying
    @Query("update Appointment a set a.hiddenFromPatientAt = :at where a.patient.id = :patientId and a.hiddenFromPatientAt is null and a.status in :terminalStatuses")
    int hidePastFromPatient(Long patientId, LocalDateTime at, List<Appointment.AppointmentStatus> terminalStatuses);
    @Modifying
    @Query("update Appointment a set a.hiddenFromDoctorAt = :at where a.doctor.id = :doctorId and a.hiddenFromDoctorAt is null and a.status in :terminalStatuses")
    int hidePastFromDoctor(Long doctorId, LocalDateTime at, List<Appointment.AppointmentStatus> terminalStatuses);
    List<Appointment> findByDoctorIdAndAppointmentDateTimeBetween(Long doctorId, LocalDateTime start, LocalDateTime end);
    boolean existsByDoctorIdAndAppointmentDateTimeAndStatusIn(
            Long doctorId, LocalDateTime appointmentDateTime, List<Appointment.AppointmentStatus> statuses);
    boolean existsByDoctorIdAndAppointmentDateTimeAfterAndAppointmentDateTimeBeforeAndStatusIn(
            Long doctorId, LocalDateTime start, LocalDateTime end, List<Appointment.AppointmentStatus> statuses);
    List<Appointment> findByPatientIdAndStatus(Long patientId, Appointment.AppointmentStatus status);
    List<Appointment> findByPatientIdInAndAppointmentDateTimeAfterOrderByAppointmentDateTimeAsc(
            List<Long> patientIds, LocalDateTime after);
    long countByDoctorIdAndStatus(Long doctorId, Appointment.AppointmentStatus status);
}
