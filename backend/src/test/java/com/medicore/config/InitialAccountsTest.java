package com.medicore.config;

import com.medicore.entity.Role;
import com.medicore.entity.User;
import com.medicore.repository.RoleRepository;
import com.medicore.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InitialAccountsTest {
    @Test
    void freshDatabaseGetsRolesAndConfiguredAdminWithoutDemoCredentials() {
        RoleRepository roles = mock(RoleRepository.class);
        UserRepository users = mock(UserRepository.class);
        PasswordEncoder passwords = mock(PasswordEncoder.class);
        when(roles.findByName(any())).thenReturn(Optional.empty());
        when(roles.save(any())).thenAnswer(call -> call.getArgument(0));
        when(users.findByEmail("admin@example.com")).thenReturn(Optional.empty());
        when(passwords.encode("unique-password-123")).thenReturn("hashed-password");
        InitialAccounts startup = new InitialAccounts(roles, users, passwords);
        ReflectionTestUtils.setField(startup, "adminEmail", "Admin@Example.com");
        ReflectionTestUtils.setField(startup, "adminPassword", "unique-password-123");

        startup.run(new DefaultApplicationArguments());

        verify(roles, times(4)).save(any(Role.class));
        verify(users).save(argThat((User user) ->
                "admin@example.com".equals(user.getEmail())
                && "hashed-password".equals(user.getPassword())
                && user.getRoles().stream().anyMatch(role -> role.getName() == Role.RoleName.ROLE_ADMIN)));
        verify(users, never()).findByEmail("admin@medicore.ai");
    }

    @Test
    void withoutBootstrapCredentialsNoAdminAccountIsCreated() {
        RoleRepository roles = mock(RoleRepository.class);
        UserRepository users = mock(UserRepository.class);
        PasswordEncoder passwords = mock(PasswordEncoder.class);
        when(roles.findByName(any())).thenAnswer(call -> {
            Role.RoleName name = call.getArgument(0);
            return Optional.of(new Role(1L, name));
        });
        InitialAccounts startup = new InitialAccounts(roles, users, passwords);
        startup.run(new DefaultApplicationArguments());
        verify(users, never()).save(any());
        assertThat(Role.RoleName.values()).hasSize(4);
    }
}
