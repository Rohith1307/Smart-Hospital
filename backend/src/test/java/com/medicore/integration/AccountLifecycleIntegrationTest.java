package com.medicore.integration;

import com.medicore.dto.request.DeleteAccountRequest;
import com.medicore.dto.request.LoginRequest;
import com.medicore.entity.Role;
import com.medicore.entity.User;
import com.medicore.exception.BadRequestException;
import com.medicore.repository.RoleRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import com.medicore.service.AccountService;
import com.medicore.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
@EnabledIfEnvironmentVariable(named = "MEDICORE_INTEGRATION", matches = "true")
class AccountLifecycleIntegrationTest {
    @Autowired private UserRepository users;
    @Autowired private RoleRepository roles;
    @Autowired private PasswordEncoder passwords;
    @Autowired private AccountService accounts;
    @Autowired private AuthService auth;

    @Test
    void deletedAccountAppearsInAdminSearchAndCannotSignIn() {
        String email = "closure-test-" + UUID.randomUUID() + "@example.com";
        Role patientRole = roles.findByName(Role.RoleName.ROLE_PATIENT).orElseThrow();
        User patient = users.saveAndFlush(User.builder().fullName("Closure Test")
                .email(email).password(passwords.encode("Example@123"))
                .roles(Set.of(patientRole)).build());
        accounts.deleteOwnAccount(new UserDetailsImpl(patient.getId(), patient.getFullName(),
                email, "", List.of()), new DeleteAccountRequest("PRIVACY", null, "Example@123"));
        users.flush();

        assertThat(accounts.search(email, 0).getContent()).singleElement()
                .extracting("status").isEqualTo("DELETED");
        LoginRequest login = new LoginRequest();
        login.setEmail(email); login.setPassword("Example@123");
        assertThatThrownBy(() -> auth.login(login)).isInstanceOf(BadRequestException.class)
                .hasMessageContaining("deleted");
    }
}
