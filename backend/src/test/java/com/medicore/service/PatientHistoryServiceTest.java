package com.medicore.service;

import com.medicore.entity.ConsultationNote;
import com.medicore.entity.Prescription;
import com.medicore.entity.User;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.repository.*;
import com.medicore.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PatientHistoryServiceTest {
    private final UserDetailsImpl patient = new UserDetailsImpl(7L, "Patient", "patient@example.com", "", List.of());

    @Test
    void patientCannotRemoveAnotherPatientsPrescription() {
        User other = new User(); other.setId(8L);
        Prescription rx = new Prescription(); rx.setPatient(other);
        PrescriptionRepository prescriptions = proxy(PrescriptionRepository.class,
                (method, args) -> Optional.of(rx));
        PatientHistoryService service = new PatientHistoryService(null, prescriptions, null, null);

        assertThatThrownBy(() -> service.hidePrescription(12L, patient))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThat(rx.getHiddenFromPatientAt()).isNull();
    }

    @Test
    void patientCannotRemovePrivateNote() {
        User owner = new User(); owner.setId(7L);
        ConsultationNote note = new ConsultationNote(); note.setPatient(owner); note.setIsPrivate(true);
        ConsultationNoteRepository notes = proxy(ConsultationNoteRepository.class,
                (method, args) -> Optional.of(note));
        PatientHistoryService service = new PatientHistoryService(notes, null, null, null);

        assertThatThrownBy(() -> service.hideNote(12L, patient))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThat(note.getHiddenFromPatientAt()).isNull();
    }

    @Test
    void clearIsScopedToSignedInPatient() {
        PrescriptionRepository prescriptions = proxy(PrescriptionRepository.class, (method, args) -> {
            assertThat(method).isEqualTo("hideAllFromPatient");
            assertThat(args[0]).isEqualTo(7L);
            return 0;
        });
        PatientHistoryService service = new PatientHistoryService(null, prescriptions, null, null);
        assertThat(service.clearPrescriptions(patient)).isZero();
    }

    @Test
    void removingFromPatientHistoryPreservesDoctorsHistory() {
        User owner = new User(); owner.setId(7L);
        Prescription rx = new Prescription(); rx.setPatient(owner);
        PrescriptionRepository prescriptions = proxy(PrescriptionRepository.class, (method, args) -> switch (method) {
            case "findByIdForUpdate" -> Optional.of(rx);
            case "save" -> rx;
            default -> throw new UnsupportedOperationException(method);
        });
        UserRepository users = proxy(UserRepository.class, (method, args) -> owner);
        AuditLogRepository audit = proxy(AuditLogRepository.class, (method, args) -> args[0]);
        PatientHistoryService service = new PatientHistoryService(null, prescriptions, audit, users);

        service.hidePrescription(12L, patient);

        assertThat(rx.getHiddenFromPatientAt()).isNotNull();
        assertThat(rx.getHiddenFromDoctorAt()).isNull();
    }

    @SuppressWarnings("unchecked")
    private <T> T proxy(Class<T> type, Handler handler) {
        return (T) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> handler.handle(method.getName(), args));
    }

    private interface Handler { Object handle(String method, Object[] args); }
}
