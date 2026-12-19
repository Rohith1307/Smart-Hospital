package com.medicore.service;

import com.medicore.entity.Appointment;
import com.medicore.entity.AuditLog;
import com.medicore.exception.ConflictException;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.repository.AppointmentRepository;
import com.medicore.repository.AuditLogRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentHistoryService {
    private static final List<Appointment.AppointmentStatus> PAST_STATUSES = List.of(
            Appointment.AppointmentStatus.COMPLETED,
            Appointment.AppointmentStatus.CANCELLED,
            Appointment.AppointmentStatus.NO_SHOW);
    private final AppointmentRepository appointments;
    private final AuditLogRepository audit;
    private final UserRepository users;

    public AppointmentHistoryService(AppointmentRepository appointments, AuditLogRepository audit,
                                     UserRepository users) {
        this.appointments = appointments;
        this.audit = audit;
        this.users = users;
    }

    @Transactional
    public void hideOne(Long id, UserDetailsImpl viewer, boolean doctor) {
        Appointment appointment = appointments.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));
        Long ownerId = doctor ? appointment.getDoctor() == null ? null : appointment.getDoctor().getId()
                : appointment.getPatient().getId();
        if (!viewer.getId().equals(ownerId))
            throw new ResourceNotFoundException("Appointment", "id", id);
        if (!PAST_STATUSES.contains(appointment.getStatus()))
            throw new ConflictException("Only completed, cancelled, or missed appointments can be removed from history");
        if (doctor) {
            if (appointment.getHiddenFromDoctorAt() != null) return;
            appointment.setHiddenFromDoctorAt(LocalDateTime.now());
        } else {
            if (appointment.getHiddenFromPatientAt() != null) return;
            appointment.setHiddenFromPatientAt(LocalDateTime.now());
        }
        appointments.save(appointment);
        log(viewer, "APPOINTMENT_HISTORY_REMOVE", id, "Removed from " + (doctor ? "doctor" : "patient") + " history");
    }

    @Transactional
    public int clearPast(UserDetailsImpl viewer, boolean doctor) {
        int count = doctor
                ? appointments.hidePastFromDoctor(viewer.getId(), LocalDateTime.now(), PAST_STATUSES)
                : appointments.hidePastFromPatient(viewer.getId(), LocalDateTime.now(), PAST_STATUSES);
        if (count > 0) log(viewer, "APPOINTMENT_HISTORY_CLEAR", null,
                "Removed " + count + " past appointments from " + (doctor ? "doctor" : "patient") + " history");
        return count;
    }

    private void log(UserDetailsImpl viewer, String action, Long id, String details) {
        audit.save(AuditLog.builder().user(users.getReferenceById(viewer.getId()))
                .action(action).resourceType("Appointment").resourceId(id).details(details).build());
    }
}
