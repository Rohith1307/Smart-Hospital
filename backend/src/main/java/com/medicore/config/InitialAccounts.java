package com.medicore.config;

import com.medicore.entity.Role;
import com.medicore.entity.User;
import com.medicore.repository.RoleRepository;
import com.medicore.repository.UserRepository;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class InitialAccounts implements ApplicationRunner {
    private final RoleRepository roles;
    private final UserRepository users;
    private final PasswordEncoder passwords;

    @Value("${BOOTSTRAP_ADMIN_EMAIL:}") private String adminEmail;
    @Value("${BOOTSTRAP_ADMIN_PASSWORD:}") private String adminPassword;

    public InitialAccounts(RoleRepository roles, UserRepository users, PasswordEncoder passwords) {
        this.roles = roles;
        this.users = users;
        this.passwords = passwords;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Map<Role.RoleName, Role> availableRoles = new EnumMap<>(Role.RoleName.class);
        for (Role.RoleName name : Role.RoleName.values()) {
            availableRoles.put(name, roles.findByName(name).orElseGet(() -> roles.save(new Role(null, name))));
        }

        boolean hasEmail = adminEmail != null && !adminEmail.isBlank();
        boolean hasPassword = adminPassword != null && !adminPassword.isBlank();
        if (!hasEmail && !hasPassword) return;
        if (!hasEmail || !hasPassword || adminPassword.length() < 12)
            throw new IllegalStateException("Set BOOTSTRAP_ADMIN_EMAIL and a BOOTSTRAP_ADMIN_PASSWORD of at least 12 characters");

        String email = adminEmail.trim().toLowerCase(Locale.ROOT);
        users.findByEmail(email).ifPresentOrElse(existing -> {
            if (existing.getRoles().stream().noneMatch(role -> role.getName() == Role.RoleName.ROLE_ADMIN))
                throw new IllegalStateException("Bootstrap admin email already belongs to a non-admin account");
        }, () -> users.save(User.builder().fullName("System Administrator")
                .email(email).password(passwords.encode(adminPassword))
                .roles(Set.of(availableRoles.get(Role.RoleName.ROLE_ADMIN))).build()));
    }
}
