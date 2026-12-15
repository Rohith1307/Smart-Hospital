package com.medicore.service;

import com.medicore.dto.request.ConsultationNoteRequest;
import com.medicore.dto.request.PrescriptionRequest;
import com.medicore.entity.Appointment;
import com.medicore.entity.Role;
import com.medicore.entity.User;
import com.medicore.exception.BadRequestException;
import com.medicore.repository.AppointmentRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DoctorServiceClinicalRecordTest {
    private final UserDetailsImpl doctor = new UserDetailsImpl(7L, "Doctor", "doctor@example.com", "", List.of());

    @Test
    void consultationCannotAttachAnotherPatientsAppointment() {
        User patient = patient(18L);
        Appointment appointment = new Appointment();
        appointment.setPatient(patient(19L));
        User appointmentDoctor = new User(); appointmentDoctor.setId(7L);
        appointment.setDoctor(appointmentDoctor);
        ConsultationNoteRequest request = new ConsultationNoteRequest();
        request.setPatientId(18L);
        request.setAppointmentId(23L);
        request.setSubjective("Follow-up");

        assertThatThrownBy(() -> service(patient, Optional.of(appointment))
                .addConsultationNote(request, doctor))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("does not belong");
    }

    @Test
    void prescriptionCannotBeCreatedForAStaffAccount() {
        User staff = new User(); staff.setId(18L);
        PrescriptionRequest request = new PrescriptionRequest();
        request.setPatientId(18L);
        request.setMedicationName("Example medication");

        assertThatThrownBy(() -> service(staff, Optional.empty())
                .createPrescription(request, doctor))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("patient account");
    }

    private DoctorService service(User patient, Optional<Appointment> appointment) {
        UserRepository users = (UserRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{UserRepository.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "findById" -> Optional.of(patient);
                    case "getReferenceById" -> { User user = new User(); user.setId(7L); yield user; }
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        AppointmentRepository appointments = (AppointmentRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{AppointmentRepository.class},
                (proxy, method, args) -> appointment);
        PatientService patientService = new PatientService(null, null, null, null, null, null, null, null);
        return new DoctorService(users, null, null, null, appointments, null, null,
                null, null, null, patientService);
    }

    private User patient(Long id) {
        User user = new User();
        user.setId(id);
        user.setRoles(Set.of(new Role(1L, Role.RoleName.ROLE_PATIENT)));
        return user;
    }
}
