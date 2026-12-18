package com.medicore.service;

import com.medicore.dto.request.StaffRegisterRequest;
import com.medicore.dto.response.StaffApplicationResponse;
import com.medicore.entity.DoctorProfile;
import com.medicore.entity.NurseProfile;
import com.medicore.entity.Role;
import com.medicore.entity.User;
import com.medicore.exception.BadRequestException;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.repository.DoctorProfileRepository;
import com.medicore.repository.NurseProfileRepository;
import com.medicore.repository.RoleRepository;
import com.medicore.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class StaffAccountService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final DoctorProfileRepository doctors;
    private final NurseProfileRepository nurses;
    private final PasswordEncoder passwords;

    public StaffAccountService(UserRepository users, RoleRepository roles, DoctorProfileRepository doctors,
                               NurseProfileRepository nurses, PasswordEncoder passwords) {
        this.users = users; this.roles = roles; this.doctors = doctors; this.nurses = nurses; this.passwords = passwords;
    }

    @Transactional
    public void requestAccount(StaffRegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw new BadRequestException("An account with this email already exists");
        Role.RoleName roleName = switch (request.role()) {
            case "DOCTOR" -> Role.RoleName.ROLE_DOCTOR;
            case "NURSE" -> Role.RoleName.ROLE_NURSE;
            default -> throw new BadRequestException("Choose doctor or nurse");
        };
        Role role = roles.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException("Staff roles must be initialized"));
        User user = User.builder().fullName(request.fullName().trim()).email(email)
                .password(passwords.encode(request.password())).phone(request.phone())
                .roles(Set.of(role)).enabled(false).build();
        users.save(user);
        if (roleName == Role.RoleName.ROLE_DOCTOR) {
            DoctorProfile profile = new DoctorProfile();
            profile.setUser(user); profile.setLicenseNumber(request.professionalId().trim());
            profile.setDepartment(request.department().trim()); profile.setSpecialty(request.specialtyOrWard().trim());
            profile.setAvailable(false); doctors.save(profile);
        } else {
            NurseProfile profile = new NurseProfile();
            profile.setUser(user); profile.setNurseId(request.professionalId().trim());
            profile.setDepartment(request.department().trim()); profile.setWard(request.specialtyOrWard().trim());
            profile.setAvailable(false); nurses.save(profile);
        }
    }

    @Transactional(readOnly = true)
    public List<StaffApplicationResponse> pending() {
        return users.findByEnabledFalseOrderByCreatedAtAsc().stream()
                .filter(user -> staffRole(user) != null && user.getDeletedAt() == null
                        && user.getRestrictedAt() == null).map(this::toResponse).toList();
    }

    @Transactional
    public void approve(Long id) {
        User user = pendingUser(id);
        if (staffRole(user) == Role.RoleName.ROLE_DOCTOR) {
            DoctorProfile profile = doctors.findByUserId(id).orElseThrow(() -> new BadRequestException("Doctor profile is missing"));
            profile.setAvailable(true); doctors.save(profile);
        } else {
            NurseProfile profile = nurses.findByUserId(id).orElseThrow(() -> new BadRequestException("Nurse profile is missing"));
            profile.setAvailable(true); nurses.save(profile);
        }
        user.setEnabled(true); users.save(user);
    }

    @Transactional
    public void reject(Long id) {
        User user = pendingUser(id);
        if (staffRole(user) == Role.RoleName.ROLE_DOCTOR) doctors.findByUserId(id).ifPresent(doctors::delete);
        else nurses.findByUserId(id).ifPresent(nurses::delete);
        users.delete(user);
    }

    private User pendingUser(Long id) {
        User user = users.findById(id).orElseThrow(() -> new ResourceNotFoundException("Staff application", "id", id));
        if (Boolean.TRUE.equals(user.getEnabled()) || staffRole(user) == null
                || user.getDeletedAt() != null || user.getRestrictedAt() != null)
            throw new BadRequestException("This is not a pending staff application");
        return user;
    }

    private Role.RoleName staffRole(User user) {
        if (user.getRoles().stream().anyMatch(role -> role.getName() == Role.RoleName.ROLE_DOCTOR)) return Role.RoleName.ROLE_DOCTOR;
        if (user.getRoles().stream().anyMatch(role -> role.getName() == Role.RoleName.ROLE_NURSE)) return Role.RoleName.ROLE_NURSE;
        return null;
    }

    private StaffApplicationResponse toResponse(User user) {
        if (staffRole(user) == Role.RoleName.ROLE_DOCTOR) {
            DoctorProfile profile = doctors.findByUserId(user.getId()).orElseThrow();
            return new StaffApplicationResponse(user.getId(), user.getFullName(), user.getEmail(), "DOCTOR",
                    profile.getLicenseNumber(), profile.getDepartment(), profile.getSpecialty());
        }
        NurseProfile profile = nurses.findByUserId(user.getId()).orElseThrow();
        return new StaffApplicationResponse(user.getId(), user.getFullName(), user.getEmail(), "NURSE",
                profile.getNurseId(), profile.getDepartment(), profile.getWard());
    }
}
