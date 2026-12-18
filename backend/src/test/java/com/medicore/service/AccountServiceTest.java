package com.medicore.service;

import com.medicore.dto.request.AccountRestrictionRequest;
import com.medicore.dto.request.DeleteAccountRequest;
import com.medicore.entity.AuditLog;
import com.medicore.entity.Role;
import com.medicore.entity.User;
import com.medicore.exception.BadRequestException;
import com.medicore.repository.AuditLogRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AccountServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder passwords = mock(PasswordEncoder.class);
    private final AuditLogRepository auditLogs = mock(AuditLogRepository.class);
    private final AccountService service = new AccountService(users, passwords, auditLogs);

    @Test
    void selfDeletionRequiresPasswordAndClosesAccess() {
        User patient = user(7L, Role.RoleName.ROLE_PATIENT);
        when(users.findById(7L)).thenReturn(Optional.of(patient));
        when(passwords.matches("wrong", "stored-hash")).thenReturn(false);

        assertThatThrownBy(() -> service.deleteOwnAccount(principal(7L),
                new DeleteAccountRequest("OTHER", "I no longer want this account", "wrong")))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("Password is incorrect");
        assertThat(patient.getDeletedAt()).isNull();
        verify(users, never()).save(any(User.class));

        when(passwords.matches("correct", "stored-hash")).thenReturn(true);
        when(passwords.encode(any(String.class))).thenReturn("unusable-new-hash");
        service.deleteOwnAccount(principal(7L),
                new DeleteAccountRequest("OTHER", "I no longer want this account", "correct"));

        assertThat(patient.getEnabled()).isFalse();
        assertThat(patient.getDeletedAt()).isNotNull();
        assertThat(patient.getDeletionReason()).isEqualTo("I no longer want this account");
        assertThat(patient.getPassword()).isEqualTo("unusable-new-hash");
        assertThat(patient.getAvatarDataUrl()).isNull();
        verify(users).save(patient);
        verify(auditLogs).save(any(AuditLog.class));
    }

    @Test
    void adminCanRestrictAndRestoreAccess() {
        User doctor = user(9L, Role.RoleName.ROLE_DOCTOR);
        User admin = user(1L, Role.RoleName.ROLE_ADMIN);
        when(users.findById(9L)).thenReturn(Optional.of(doctor));
        when(users.findById(1L)).thenReturn(Optional.of(admin));

        service.setRestriction(9L, principal(1L),
                new AccountRestrictionRequest(true, "Access review required"));
        assertThat(doctor.getEnabled()).isFalse();
        assertThat(doctor.getRestrictedAt()).isNotNull();

        service.setRestriction(9L, principal(1L), new AccountRestrictionRequest(false, null));
        assertThat(doctor.getEnabled()).isTrue();
        assertThat(doctor.getRestrictedAt()).isNull();
        verify(users, times(2)).save(doctor);
    }

    @Test
    void adminDeletionRequiresOwnPasswordAndCannotBeRestored() {
        User patient = user(9L, Role.RoleName.ROLE_PATIENT);
        User admin = user(1L, Role.RoleName.ROLE_ADMIN);
        when(users.findById(9L)).thenReturn(Optional.of(patient));
        when(users.findById(1L)).thenReturn(Optional.of(admin));
        when(passwords.matches("admin-pass", "stored-hash")).thenReturn(true);
        when(passwords.encode(any(String.class))).thenReturn("new-hash");

        service.deleteManagedAccount(9L, principal(1L),
                new DeleteAccountRequest("PRIVACY", null, "admin-pass"));

        assertThat(patient.getDeletedAt()).isNotNull();
        assertThat(patient.getEnabled()).isFalse();
        assertThatThrownBy(() -> service.setRestriction(9L, principal(1L),
                new AccountRestrictionRequest(false, null)))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("deleted account");
    }

    private User user(Long id, Role.RoleName roleName) {
        User user = User.builder().fullName("Test User").email("user@example.com")
                .password("stored-hash").roles(Set.of(new Role(1L, roleName))).build();
        user.setId(id);
        return user;
    }

    private UserDetailsImpl principal(Long id) {
        return new UserDetailsImpl(id, "Test User", "user@example.com", "", List.of());
    }
}
