package com.medicore.service;

import com.medicore.dto.request.DoctorAppointmentRequest;
import com.medicore.entity.Appointment;
import com.medicore.entity.Notification;
import com.medicore.entity.Role;
import com.medicore.entity.User;
import com.medicore.exception.ConflictException;
import com.medicore.repository.AppointmentRepository;
import com.medicore.repository.DoctorProfileRepository;
import com.medicore.repository.NotificationRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import com.medicore.websocket.QueueWebSocketService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DoctorAppointmentBookingTest {
    @Test
    void doctorBookingIsConfirmedAndNotifiesPatient() {
        AppointmentRepository appointments = mock(AppointmentRepository.class);
        UserRepository users = mock(UserRepository.class);
        NotificationRepository notifications = mock(NotificationRepository.class);
        PatientService patients = new PatientService(null, null, null, null, null, null, null, null);
        AtomicInteger pushes = new AtomicInteger();
        QueueWebSocketService websocket = new QueueWebSocketService(null) {
            @Override public void sendUserNotification(String email) {
                assertThat(email).isEqualTo("patient@example.com"); pushes.incrementAndGet();
            }
        };
        AppointmentService service = new AppointmentService(appointments, users, mock(DoctorProfileRepository.class),
                notifications, patients, websocket);
        Role patientRole = new Role(1L, Role.RoleName.ROLE_PATIENT);
        User patient = User.builder().fullName("Patient").email("patient@example.com").roles(Set.of(patientRole)).build();
        patient.setId(7L);
        User doctor = User.builder().fullName("Dr. Lee").email("doctor@example.com").build();
        doctor.setId(3L);
        when(users.findById(7L)).thenReturn(Optional.of(patient));
        when(users.findByIdForUpdate(3L)).thenReturn(Optional.of(doctor));
        when(appointments.save(any(Appointment.class))).thenAnswer(call -> call.getArgument(0));
        var date = LocalDateTime.of(2026, 12, 17, 22, 1);

        service.bookForPatient(new DoctorAppointmentRequest(7L, date, "Cardiology", "Follow up"),
                new UserDetailsImpl(3L, "Dr. Lee", "doctor@example.com", "", List.of()));

        var appointment = org.mockito.ArgumentCaptor.forClass(Appointment.class);
        var notification = org.mockito.ArgumentCaptor.forClass(Notification.class);
        verify(appointments).save(appointment.capture());
        verify(notifications).save(notification.capture());
        assertThat(pushes.get()).isEqualTo(1);
        assertThat(appointment.getValue().getStatus()).isEqualTo(Appointment.AppointmentStatus.CONFIRMED);
        assertThat(appointment.getValue().getPatient()).isSameAs(patient);
        assertThat(notification.getValue().getUser()).isSameAs(patient);
        assertThat(notification.getValue().getResourceType()).isEqualTo("appointment");
        assertThat(notification.getValue().getMessage())
                .contains("17 Dec 2026 at 10:01 PM")
                .doesNotContain("2026-12-17T22:01");
        verify(users).findByIdForUpdate(3L);
        verify(appointments).existsByDoctorIdAndAppointmentDateTimeAndStatusIn(eq(3L), eq(date), anyList());
        verify(appointments, never()).existsByDoctorIdAndAppointmentDateTimeAfterAndAppointmentDateTimeBeforeAndStatusIn(
                any(), any(), any(), anyList());
    }

    @Test
    void doctorCannotScheduleOverAnExistingPatientBooking() {
        AppointmentRepository appointments = mock(AppointmentRepository.class);
        UserRepository users = mock(UserRepository.class);
        PatientService patients = new PatientService(null, null, null, null, null, null, null, null);
        User doctor = new User(); doctor.setId(3L);
        User patient = User.builder().roles(Set.of(new Role(1L, Role.RoleName.ROLE_PATIENT))).build();
        patient.setId(7L);
        LocalDateTime slot = LocalDateTime.of(2027, 1, 20, 14, 0);
        when(users.findByIdForUpdate(3L)).thenReturn(Optional.of(doctor));
        when(users.findById(7L)).thenReturn(Optional.of(patient));
        when(appointments.existsByDoctorIdAndAppointmentDateTimeAndStatusIn(eq(3L), eq(slot), anyList()))
                .thenReturn(true);
        AppointmentService service = new AppointmentService(appointments, users, null, null, patients, null);

        assertThatThrownBy(() -> service.bookForPatient(new DoctorAppointmentRequest(7L, slot, null, null),
                new UserDetailsImpl(3L, "Doctor", "doctor@example.com", "", List.of())))
                .isInstanceOf(ConflictException.class).hasMessageContaining("already booked");
        verify(appointments, never()).save(any(Appointment.class));
        verify(appointments).existsByDoctorIdAndAppointmentDateTimeAndStatusIn(eq(3L), eq(slot), anyList());
    }
}
