package com.medicore.service;

import com.medicore.entity.ConsultationNote;
import com.medicore.entity.Prescription;
import com.medicore.entity.User;
import com.medicore.repository.ConsultationNoteRepository;
import com.medicore.repository.PrescriptionRepository;
import com.medicore.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class PatientServiceRecordsTest {
    private final UserDetailsImpl patient = new UserDetailsImpl(17L, "Patient", "patient@example.com", "", List.of());

    @Test
    void patientNotesQueryOnlyTheirNonPrivateNotes() {
        User doctor = new User();
        doctor.setId(4L);
        doctor.setFullName("Dr Chen");
        ConsultationNote note = ConsultationNote.builder().doctor(doctor)
                .subjective("Follow up visit").assessment("Reviewed by clinician")
                .isPrivate(false).build();
        AtomicReference<String> invokedMethod = new AtomicReference<>();
        ConsultationNoteRepository notes = (ConsultationNoteRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{ConsultationNoteRepository.class},
                (proxy, method, args) -> {
                    invokedMethod.set(method.getName() + ":" + args[0]);
                    return List.of(note);
                });
        PatientService service = new PatientService(null, null, null, null, null, notes, null, null);

        var result = service.getMyConsultationNotes(patient);

        assertThat(invokedMethod.get()).isEqualTo("findByPatientIdAndIsPrivateFalseAndHiddenFromPatientAtIsNullOrderByCreatedAtDesc:17");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPatientId()).isEqualTo(17L);
        assertThat(result.get(0).getDoctorName()).isEqualTo("Dr Chen");
        assertThat(result.get(0).getIsPrivate()).isFalse();
    }

    @Test
    void patientPrescriptionsQueryOnlyTheirRecords() {
        User doctor = new User();
        doctor.setId(4L);
        doctor.setFullName("Dr Chen");
        Prescription prescription = Prescription.builder().doctor(doctor)
                .medicationName("Example medication").prescribedDate(LocalDate.of(2026, 12, 1)).build();
        AtomicReference<String> invokedMethod = new AtomicReference<>();
        PrescriptionRepository prescriptions = (PrescriptionRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{PrescriptionRepository.class},
                (proxy, method, args) -> {
                    invokedMethod.set(method.getName() + ":" + args[0]);
                    return List.of(prescription);
                });
        PatientService service = new PatientService(null, null, null, null, null, null, prescriptions, null);

        var result = service.getMyPrescriptions(patient);

        assertThat(invokedMethod.get()).isEqualTo("findByPatientIdAndHiddenFromPatientAtIsNullOrderByCreatedAtDesc:17");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPatientId()).isEqualTo(17L);
        assertThat(result.get(0).getMedicationName()).isEqualTo("Example medication");
    }
}
