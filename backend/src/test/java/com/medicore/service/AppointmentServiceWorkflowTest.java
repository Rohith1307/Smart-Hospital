package com.medicore.service;

import com.medicore.dto.request.AppointmentRequest;
import com.medicore.entity.Appointment;
import com.medicore.entity.DoctorProfile;
import com.medicore.entity.Notification;
import com.medicore.entity.User;
import com.medicore.exception.ConflictException;
import com.medicore.repository.AppointmentRepository;
import com.medicore.repository.DoctorProfileRepository;
import com.medicore.repository.NotificationRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import com.medicore.websocket.QueueWebSocketService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AppointmentServiceWorkflowTest {
    private final User patient = user(1L, "Patient", "patient@example.com");
    private final User doctor = user(2L, "Doctor", "doctor@example.com");
    private final List<Notification> notices = new ArrayList<>();
    private final List<String> pushedEmails = new ArrayList<>();
    private Appointment savedAppointment;

    @Test
    void bookingNotifiesBothPeopleWithoutClaimingConfirmation() {
        AppointmentRequest request = new AppointmentRequest();
        request.setDoctorId(2L);
        request.setAppointmentDateTime(LocalDateTime.now().plusDays(2));

        var result = service().bookAppointment(request, principal(1L, "ROLE_PATIENT"));

        assertThat(result.getStatus()).isEqualTo(Appointment.AppointmentStatus.SCHEDULED);
        assertThat(result.getDoctorId()).isEqualTo(2L);
        assertThat(result.getSpecialty()).isEqualTo("Cardiology");
        assertThat(notices).hasSize(2);
        assertThat(notices.get(0).getUser()).isSameAs(patient);
        assertThat(notices.get(0).getMessage()).contains("awaiting confirmation");
        assertThat(notices.get(1).getUser()).isSameAs(doctor);
        assertThat(pushedEmails).containsExactlyInAnyOrder(patient.getEmail(), doctor.getEmail());
    }

    @Test
    void confirmingNotifiesPatientOnce() {
        AppointmentService service = service();
        AppointmentRequest request = new AppointmentRequest();
        request.setDoctorId(2L);
        request.setAppointmentDateTime(LocalDateTime.now().plusDays(2));
        service.bookAppointment(request, principal(1L, "ROLE_PATIENT"));
        notices.clear();
        pushedEmails.clear();

        service.updateStatus(9L, Appointment.AppointmentStatus.CONFIRMED, principal(2L, "ROLE_DOCTOR"));
        service.updateStatus(9L, Appointment.AppointmentStatus.CONFIRMED, principal(2L, "ROLE_DOCTOR"));

        assertThat(notices).hasSize(1);
        assertThat(notices.get(0).getMessage()).contains("confirmed");
        assertThat(pushedEmails).containsExactly(patient.getEmail());
    }

    @Test
    void completedVisitCannotBeReopenedOrRenotified() {
        AppointmentService service = service();
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(LocalDateTime.now().minusDays(1));
        appointment.setStatus(Appointment.AppointmentStatus.COMPLETED);
        savedAppointment = appointment;

        assertThatThrownBy(() -> service.updateStatus(9L, Appointment.AppointmentStatus.SCHEDULED,
                principal(2L, "ROLE_DOCTOR")))
                .isInstanceOf(ConflictException.class);
        assertThat(notices).isEmpty();
        assertThat(pushedEmails).isEmpty();
    }

    private AppointmentService service() {
        AppointmentRepository appointments = (AppointmentRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{AppointmentRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "save" -> { savedAppointment = (Appointment) args[0]; yield savedAppointment; }
                    case "findByIdForUpdate" -> Optional.of(savedAppointment);
                    case "existsByDoctorIdAndAppointmentDateTimeAfterAndAppointmentDateTimeBeforeAndStatusIn" -> false;
                    case "existsByDoctorIdAndAppointmentDateTimeAndStatusIn" -> false;
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        UserRepository users = (UserRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getReferenceById" -> patient;
                    case "findByIdForUpdate" -> Optional.of(doctor);
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        DoctorProfile profile = new DoctorProfile();
        profile.setAvailable(true);
        profile.setSpecialty("Cardiology");
        DoctorProfileRepository profiles = (DoctorProfileRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{DoctorProfileRepository.class},
                (proxy, method, args) -> Optional.of(profile));
        NotificationRepository notifications = (NotificationRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{NotificationRepository.class},
                (proxy, method, args) -> { notices.add((Notification) args[0]); return args[0]; });
        QueueWebSocketService websocket = new QueueWebSocketService(null) {
            @Override public void sendUserNotification(String email) { pushedEmails.add(email); }
        };
        PatientService patients = new PatientService(null, null, null, null, null, null, null, null);
        return new AppointmentService(appointments, users, profiles, notifications, patients, websocket);
    }

    private User user(Long id, String name, String email) {
        User user = new User();
        user.setId(id);
        user.setFullName(name);
        user.setEmail(email);
        return user;
    }

    private UserDetailsImpl principal(Long id, String role) {
        return new UserDetailsImpl(id, "User", "user@example.com", "",
                List.of(new SimpleGrantedAuthority(role)));
    }
}
