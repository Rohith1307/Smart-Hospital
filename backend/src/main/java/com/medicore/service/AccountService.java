package com.medicore.service;

import com.medicore.dto.request.AccountRestrictionRequest;
import com.medicore.dto.request.DeleteAccountRequest;
import com.medicore.dto.response.AccountSummaryResponse;
import com.medicore.entity.AuditLog;
import com.medicore.entity.Role;
import com.medicore.entity.User;
import com.medicore.exception.BadRequestException;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.repository.AuditLogRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AccountService {
    private static final Map<String, String> REASONS = Map.of(
            "NO_LONGER_NEEDED", "I no longer need this account",
            "PRIVACY", "Privacy concerns",
            "DIFFICULT_TO_USE", "Difficulty using the application",
            "SWITCHING_PROVIDER", "Switching care providers");
    private static final List<Role.RoleName> MANAGED_ROLES = List.of(
            Role.RoleName.ROLE_PATIENT, Role.RoleName.ROLE_DOCTOR, Role.RoleName.ROLE_NURSE);

    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final AuditLogRepository auditLogs;

    public AccountService(UserRepository users, PasswordEncoder passwords, AuditLogRepository auditLogs) {
        this.users = users; this.passwords = passwords; this.auditLogs = auditLogs;
    }

    @Transactional
    public void deleteOwnAccount(UserDetailsImpl current, DeleteAccountRequest request) {
        User user = findUser(current.getId());
        if (isAdmin(user)) throw new BadRequestException("An administrator account cannot be deleted here");
        verifyPassword(user, request.password());
        delete(user, user, reason(request));
    }

    @Transactional
    public void deleteManagedAccount(Long id, UserDetailsImpl administrator, DeleteAccountRequest request) {
        User admin = findUser(administrator.getId());
        verifyPassword(admin, request.password());
        User target = managedUser(id);
        delete(target, admin, reason(request));
    }

    @Transactional(readOnly = true)
    public Page<AccountSummaryResponse> search(String query, int page) {
        if (page < 0) throw new BadRequestException("Page must be zero or greater");
        String term = query == null ? "" : query.trim();
        if (term.length() > 100) throw new BadRequestException("Search is too long");
        return users.searchManagedAccounts(MANAGED_ROLES, term,
                PageRequest.of(page, 20, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(user -> new AccountSummaryResponse(user.getId(), user.getFullName(),
                        user.getEmail(), role(user), status(user)));
    }

    @Transactional
    public AccountSummaryResponse setRestriction(Long id, UserDetailsImpl administrator,
                                                 AccountRestrictionRequest request) {
        User target = managedUser(id);
        if (target.getDeletedAt() != null) throw new BadRequestException("A deleted account cannot be changed");
        if (!Boolean.TRUE.equals(target.getEnabled()) && target.getRestrictedAt() == null)
            throw new BadRequestException("Approve this staff account before changing its access");
        if (request.restricted() == (target.getRestrictedAt() != null))
            return new AccountSummaryResponse(target.getId(), target.getFullName(), target.getEmail(),
                    role(target), status(target));
        if (request.restricted() && (request.reason() == null || request.reason().trim().length() < 5))
            throw new BadRequestException("Enter a reason for restricting this account");
        target.setRestrictedAt(request.restricted() ? LocalDateTime.now() : null);
        target.setEnabled(!request.restricted());
        users.save(target);
        auditLogs.save(AuditLog.builder().user(findUser(administrator.getId()))
                .action(request.restricted() ? "ACCOUNT_RESTRICTED" : "ACCOUNT_UNRESTRICTED")
                .resourceType("User").resourceId(id)
                .details(request.restricted() ? request.reason().trim() : "Access restored").build());
        return new AccountSummaryResponse(target.getId(), target.getFullName(), target.getEmail(),
                role(target), status(target));
    }

    private void delete(User target, User actor, String reason) {
        if (target.getDeletedAt() != null) throw new BadRequestException("This account is already deleted");
        target.setDeletedAt(LocalDateTime.now());
        target.setRestrictedAt(null);
        target.setEnabled(false);
        target.setDeletionReason(reason);
        target.setPassword(passwords.encode(UUID.randomUUID().toString()));
        target.setPhone(null);
        target.setAvatarDataUrl(null);
        users.save(target);
        auditLogs.save(AuditLog.builder().user(actor).action("ACCOUNT_DELETED")
                .resourceType("User").resourceId(target.getId()).details(reason).build());
    }

    private String reason(DeleteAccountRequest request) {
        if ("OTHER".equals(request.reason())) {
            String detail = request.otherReason() == null ? "" : request.otherReason().trim();
            if (detail.length() < 10) throw new BadRequestException("Please explain your reason in at least 10 characters");
            return detail;
        }
        String label = REASONS.get(request.reason());
        if (label == null) throw new BadRequestException("Choose a reason for deleting the account");
        return label;
    }

    private void verifyPassword(User actor, String password) {
        if (!passwords.matches(password, actor.getPassword()))
            throw new BadRequestException("Password is incorrect");
    }

    private User managedUser(Long id) {
        User user = findUser(id);
        if (isAdmin(user) || MANAGED_ROLES.stream().noneMatch(name -> user.getRoles().stream()
                .anyMatch(role -> role.getName() == name)))
            throw new BadRequestException("Only patient, doctor, and nurse accounts can be managed here");
        return user;
    }

    private User findUser(Long id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("Account", "id", id));
    }

    private boolean isAdmin(User user) {
        return user.getRoles().stream().anyMatch(role -> role.getName() == Role.RoleName.ROLE_ADMIN);
    }

    private String role(User user) {
        return user.getRoles().stream().filter(role -> MANAGED_ROLES.contains(role.getName()))
                .map(role -> role.getName().name().replace("ROLE_", "")).findFirst().orElse("UNKNOWN");
    }

    private String status(User user) {
        if (user.getDeletedAt() != null) return "DELETED";
        if (user.getRestrictedAt() != null) return "RESTRICTED";
        return Boolean.TRUE.equals(user.getEnabled()) ? "ACTIVE" : "PENDING";
    }
}
