package com.medicore.service;

import com.medicore.entity.Role;
import com.medicore.entity.User;
import com.medicore.exception.BadRequestException;
import com.medicore.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DoctorPatientSearchTest {
    @Test
    void partialEmailSearchIsNormalizedAndLimited() {
        UserRepository users = mock(UserRepository.class);
        DoctorService service = new DoctorService(users, null, null, null, null, null,
                null, null, null, null, null);
        User patient = User.builder().fullName("Alex Johnson").email("alex.johnson@example.com").build();
        patient.setId(7L);
        when(users.searchActivePatientsByEmail(Role.RoleName.ROLE_PATIENT, "alex", PageRequest.of(0, 10)))
                .thenReturn(List.of(patient));

        var matches = service.searchPatients("  AlEx  ");

        assertThat(matches).hasSize(1);
        assertThat(matches.get(0).id()).isEqualTo(7L);
        verify(users).searchActivePatientsByEmail(Role.RoleName.ROLE_PATIENT, "alex", PageRequest.of(0, 10));
        assertThatThrownBy(() -> service.searchPatients("a")).isInstanceOf(BadRequestException.class);
    }
}
