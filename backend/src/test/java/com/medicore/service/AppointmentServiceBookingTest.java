package com.medicore.service;

import com.medicore.dto.request.AppointmentRequest;
import com.medicore.entity.DoctorProfile;
import com.medicore.entity.User;
import com.medicore.exception.BadRequestException;
import com.medicore.exception.ConflictException;
import com.medicore.entity.Appointment;
import com.medicore.repository.AppointmentRepository;
import com.medicore.repository.DoctorProfileRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;
import jakarta.validation.Validation;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import static org.mockito.Mockito.*;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
class AppointmentServiceBookingTest {
    private final UserDetailsImpl patient = new UserDetailsImpl(1L, "Patient", "patient@example.com", "", List.of());

    @Test
    void doctorIsRequiredForBooking() {
        AppointmentRequest request = requestFor(null);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(request))
                    .extracting(v -> v.getPropertyPath().toString()).contains("doctorId");
        }
    }

    @Test
    void cannotBookAnExistingUserWithoutADoctorProfile() {
        AppointmentRequest request = requestFor(2L);
        AppointmentService service = service(new User(), Optional.empty());

        assertThatThrownBy(() -> service.bookAppointment(request, patient))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("valid doctor");
    }

    @Test
    void cannotBookAnUnavailableDoctor() {
        AppointmentRequest request = requestFor(2L);
        User doctor = new User();
        DoctorProfile profile = new DoctorProfile();
        profile.setAvailable(false);
        AppointmentService service = service(doctor, Optional.of(profile));

        assertThatThrownBy(() -> service.bookAppointment(request, patient))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("not available");
    }

    @Test
    void patientCannotBookADoctorUnderAnotherSpecialty() {
        AppointmentRequest request = requestFor(2L);
        request.setSpecialty("Dermatology");
        User doctor = new User(); doctor.setEnabled(true);
        DoctorProfile profile = new DoctorProfile();
        profile.setAvailable(true);
        profile.setSpecialty("Cardiology");

        assertThatThrownBy(() -> service(doctor, Optional.of(profile)).bookAppointment(request, patient))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("does not match this doctor");
    }

    @Test
    void patientCannotBookADoctorsReservedTime() {
        AppointmentRepository appointments = mock(AppointmentRepository.class);
        UserRepository users = mock(UserRepository.class);
        DoctorProfileRepository profiles = mock(DoctorProfileRepository.class);
        User doctor = new User(); doctor.setId(2L); doctor.setEnabled(true);
        DoctorProfile profile = new DoctorProfile(); profile.setAvailable(true);
        LocalDateTime slot = LocalDateTime.of(2027, 1, 20, 14, 0);
        when(users.findByIdForUpdate(2L)).thenReturn(Optional.of(doctor));
        when(profiles.findByUserId(2L)).thenReturn(Optional.of(profile));
        when(appointments.existsByDoctorIdAndAppointmentDateTimeAfterAndAppointmentDateTimeBeforeAndStatusIn(
                eq(2L), eq(slot.minusHours(2)), eq(slot.plusHours(2)), anyList()))
                .thenReturn(true);
        AppointmentRequest request = requestFor(2L); request.setAppointmentDateTime(slot);
        AppointmentService service = new AppointmentService(appointments, users, profiles, null, null, null);

        assertThatThrownBy(() -> service.bookAppointment(request, patient))
                .isInstanceOf(ConflictException.class).hasMessageContaining("at least 2 hours apart");
        verify(appointments, never()).save(any(Appointment.class));
        verify(users).findByIdForUpdate(2L);
        verify(appointments).existsByDoctorIdAndAppointmentDateTimeAfterAndAppointmentDateTimeBeforeAndStatusIn(
                eq(2L), eq(slot.minusHours(2)), eq(slot.plusHours(2)),
                eq(List.of(Appointment.AppointmentStatus.SCHEDULED, Appointment.AppointmentStatus.CONFIRMED,
                        Appointment.AppointmentStatus.IN_PROGRESS)));
    }

    private AppointmentService service(User doctor, Optional<DoctorProfile> profile) {
        AppointmentRepository appointments = (AppointmentRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{AppointmentRepository.class},
                (proxy, method, args) -> { throw new AssertionError("Appointment must not be saved"); });
        UserRepository users = (UserRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getReferenceById" -> new User();
                    case "findByIdForUpdate" -> Optional.of(doctor);
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        DoctorProfileRepository profiles = (DoctorProfileRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{DoctorProfileRepository.class},
                (proxy, method, args) -> profile);
        return new AppointmentService(appointments, users, profiles, null, null, null);
    }

    private AppointmentRequest requestFor(Long doctorId) {
        AppointmentRequest request = new AppointmentRequest();
        request.setDoctorId(doctorId);
        return request;
    }
}
