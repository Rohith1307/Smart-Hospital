package com.medicore.service;

import com.medicore.entity.Appointment;
import com.medicore.entity.User;
import com.medicore.exception.ConflictException;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.repository.AppointmentRepository;
import com.medicore.repository.AuditLogRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AppointmentHistoryServiceTest {
    private final UserDetailsImpl patient = new UserDetailsImpl(7L, "Patient", "patient@example.com", "", List.of());

    @Test
    void activeAppointmentCannotBeRemoved() {
        Appointment appointment = appointment(7L, 8L, Appointment.AppointmentStatus.CONFIRMED);
        assertThatThrownBy(() -> service(appointment).hideOne(12L, patient, false))
                .isInstanceOf(ConflictException.class);
        assertThat(appointment.getHiddenFromPatientAt()).isNull();
    }

    @Test
    void patientCannotRemoveAnotherPatientsAppointment() {
        Appointment appointment = appointment(9L, 8L, Appointment.AppointmentStatus.COMPLETED);
        assertThatThrownBy(() -> service(appointment).hideOne(12L, patient, false))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThat(appointment.getHiddenFromPatientAt()).isNull();
    }

    @Test
    void patientRemovalKeepsDoctorHistoryVisible() {
        Appointment appointment = appointment(7L, 8L, Appointment.AppointmentStatus.COMPLETED);
        service(appointment).hideOne(12L, patient, false);
        assertThat(appointment.getHiddenFromPatientAt()).isNotNull();
        assertThat(appointment.getHiddenFromDoctorAt()).isNull();
    }

    @Test
    void clearOnlyTargetsTerminalAppointmentsForCurrentPatient() {
        AppointmentRepository appointments = proxy(AppointmentRepository.class, (method, args) -> {
            assertThat(method).isEqualTo("hidePastFromPatient");
            assertThat(args[0]).isEqualTo(7L);
            @SuppressWarnings("unchecked")
            List<Appointment.AppointmentStatus> statuses = (List<Appointment.AppointmentStatus>) args[2];
            assertThat(statuses).containsExactlyInAnyOrder(
                    Appointment.AppointmentStatus.COMPLETED,
                    Appointment.AppointmentStatus.CANCELLED,
                    Appointment.AppointmentStatus.NO_SHOW);
            return 0;
        });
        assertThat(new AppointmentHistoryService(appointments, null, null).clearPast(patient, false)).isZero();
    }

    private Appointment appointment(Long patientId, Long doctorId, Appointment.AppointmentStatus status) {
        User owner = new User(); owner.setId(patientId);
        User doctor = new User(); doctor.setId(doctorId);
        Appointment appointment = new Appointment();
        appointment.setPatient(owner); appointment.setDoctor(doctor); appointment.setStatus(status);
        return appointment;
    }

    private AppointmentHistoryService service(Appointment appointment) {
        AppointmentRepository appointments = proxy(AppointmentRepository.class, (method, args) -> switch (method) {
            case "findByIdForUpdate" -> Optional.of(appointment);
            case "save" -> appointment;
            default -> throw new UnsupportedOperationException(method);
        });
        UserRepository users = proxy(UserRepository.class, (method, args) -> appointment.getPatient());
        AuditLogRepository audit = proxy(AuditLogRepository.class, (method, args) -> args[0]);
        return new AppointmentHistoryService(appointments, audit, users);
    }

    @SuppressWarnings("unchecked")
    private <T> T proxy(Class<T> type, Handler handler) {
        return (T) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> handler.handle(method.getName(), args));
    }

    private interface Handler { Object handle(String method, Object[] args); }
}
