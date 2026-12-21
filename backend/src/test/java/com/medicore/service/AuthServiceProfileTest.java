package com.medicore.service;

import com.medicore.dto.request.ChangePasswordRequest;
import com.medicore.dto.request.UpdateAccountProfileRequest;
import com.medicore.entity.User;
import com.medicore.entity.PatientProfile;
import com.medicore.entity.Role;
import com.medicore.exception.BadRequestException;
import com.medicore.repository.PatientProfileRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceProfileTest {
    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder passwords = mock(PasswordEncoder.class);
    private final AuthService service = new AuthService(users, null, null, passwords, null, null);
    private final UserDetailsImpl nurse = new UserDetailsImpl(7L, "Nurse", "nurse@example.com", "",
            List.of(new SimpleGrantedAuthority("ROLE_NURSE")));

    @Test
    void updatesOnlyTheSignedInUsersContactDetails() {
        User user = new User(); user.setId(7L); user.setFullName("Old Name");
        user.setEmail("nurse@example.com"); user.setPassword("stored-hash");
        when(users.findById(7L)).thenReturn(Optional.of(user));

        var result = service.updateCurrentUser(nurse, new UpdateAccountProfileRequest(" Nurse Maria ",
                "nurse@example.com", null, "+15552000001", null));

        assertThat(result.getFullName()).isEqualTo("Nurse Maria");
        assertThat(result.getPhone()).isEqualTo("+15552000001");
        assertThat(user.getEmail()).isEqualTo("nurse@example.com");
        assertThat(user.getPassword()).isEqualTo("stored-hash");
        verify(users).save(user);
    }

    @Test
    void changingEmailRequiresPasswordAndRejectsDuplicates() {
        User user = new User(); user.setId(7L); user.setFullName("Nurse Maria");
        user.setEmail("nurse@example.com"); user.setPassword("stored-hash");
        when(users.findById(7L)).thenReturn(Optional.of(user));
        var request = new UpdateAccountProfileRequest("Nurse Maria", "NEW@example.com", "wrong", "", null);

        assertThatThrownBy(() -> service.updateCurrentUser(nurse, request))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("current password");
        verify(users, never()).save(any());

        when(passwords.matches("correct", "stored-hash")).thenReturn(true);
        when(users.existsByEmail("new@example.com")).thenReturn(true);
        assertThatThrownBy(() -> service.updateCurrentUser(nurse,
                new UpdateAccountProfileRequest("Nurse Maria", "NEW@example.com", "correct", "", null)))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("already exists");
        assertThat(user.getEmail()).isEqualTo("nurse@example.com");

        when(users.existsByEmail("new@example.com")).thenReturn(false);
        var updated = service.updateCurrentUser(nurse,
                new UpdateAccountProfileRequest("Nurse Maria", "NEW@example.com", "correct", "", null));
        assertThat(updated.getEmail()).isEqualTo("new@example.com");
        verify(users).save(user);
    }

    @Test
    void patientCanUpdateDateOfBirthWithAccountDetails() {
        PatientProfileRepository profiles = mock(PatientProfileRepository.class);
        AuthService patientService = new AuthService(users, null, profiles, passwords, null, null);
        User patient = new User(); patient.setId(9L); patient.setFullName("Alex");
        patient.setEmail("alex@example.com");
        patient.setRoles(Set.of(new Role(1L, Role.RoleName.ROLE_PATIENT)));
        PatientProfile profile = new PatientProfile();
        profile.setDateOfBirth(LocalDate.of(1990, 5, 15));
        when(users.findById(9L)).thenReturn(Optional.of(patient));
        when(profiles.findByUserId(9L)).thenReturn(Optional.of(profile));
        UserDetailsImpl principal = new UserDetailsImpl(9L, "Alex", "alex@example.com", "",
                List.of(new SimpleGrantedAuthority("ROLE_PATIENT")));

        patientService.updateCurrentUser(principal, new UpdateAccountProfileRequest(
                "Alex Johnson", "alex@example.com", null, "", LocalDate.of(1991, 6, 20)));

        assertThat(profile.getDateOfBirth()).isEqualTo(LocalDate.of(1991, 6, 20));
        assertThat(patient.getFullName()).isEqualTo("Alex Johnson");
        verify(profiles).save(profile);
        verify(users).save(patient);
    }

    @Test
    void passwordChangeRequiresCurrentPassword() {
        User user = new User(); user.setId(7L); user.setPassword("stored-hash");
        when(users.findById(7L)).thenReturn(Optional.of(user));
        when(passwords.matches("wrong", "stored-hash")).thenReturn(false);

        assertThatThrownBy(() -> service.changePassword(nurse, new ChangePasswordRequest("wrong", "New@123")))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("Current password");
        verify(users, never()).save(any());

        when(passwords.matches("correct", "stored-hash")).thenReturn(true);
        when(passwords.matches("New@123", "stored-hash")).thenReturn(false);
        when(passwords.encode("New@123")).thenReturn("new-hash");
        service.changePassword(nurse, new ChangePasswordRequest("correct", "New@123"));
        assertThat(user.getPassword()).isEqualTo("new-hash");
        verify(users).save(user);
    }
}
