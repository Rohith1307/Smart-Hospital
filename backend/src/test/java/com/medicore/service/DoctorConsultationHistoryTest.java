package com.medicore.service;

import com.medicore.entity.ConsultationNote;
import com.medicore.entity.User;
import com.medicore.repository.ConsultationNoteRepository;
import com.medicore.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DoctorConsultationHistoryTest {
    @Test
    void historyQueriesOnlySignedInDoctorsNotes() {
        User doctor = new User(); doctor.setId(7L); doctor.setFullName("Doctor");
        User patient = new User(); patient.setId(8L); patient.setFullName("Patient");
        ConsultationNote note = ConsultationNote.builder().doctor(doctor).patient(patient)
                .subjective("Follow-up").isPrivate(true).build();
        ConsultationNoteRepository notes = (ConsultationNoteRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{ConsultationNoteRepository.class},
                (proxy, method, args) -> {
                    assertThat(method.getName()).isEqualTo("findByDoctorIdAndHiddenFromDoctorAtIsNullOrderByCreatedAtDesc");
                    assertThat(args[0]).isEqualTo(7L);
                    return List.of(note);
                });
        DoctorService service = new DoctorService(null, null, notes, null, null, null,
                null, null, null, null, null);

        var result = service.getMyNotes(new UserDetailsImpl(7L, "Doctor", "doctor@example.com", "", List.of()));
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPatientName()).isEqualTo("Patient");
        assertThat(result.get(0).getIsPrivate()).isTrue();
    }
}
