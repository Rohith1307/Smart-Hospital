package com.medicore.service;

import com.medicore.dto.request.StaffRegisterRequest;
import com.medicore.entity.DoctorProfile;
import com.medicore.entity.Role;
import com.medicore.entity.User;
import com.medicore.repository.DoctorProfileRepository;
import com.medicore.repository.NurseProfileRepository;
import com.medicore.repository.RoleRepository;
import com.medicore.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StaffAccountServiceTest {
    @Test
    void doctorCannotSignInOrAppearAvailableUntilApproval() {
        UserRepository users = mock(UserRepository.class);
        RoleRepository roles = mock(RoleRepository.class);
        DoctorProfileRepository doctors = mock(DoctorProfileRepository.class);
        NurseProfileRepository nurses = mock(NurseProfileRepository.class);
        PasswordEncoder passwords = mock(PasswordEncoder.class);
        StaffAccountService service = new StaffAccountService(users, roles, doctors, nurses, passwords);
        Role doctorRole = new Role(2L, Role.RoleName.ROLE_DOCTOR);
        when(roles.findByName(Role.RoleName.ROLE_DOCTOR)).thenReturn(Optional.of(doctorRole));
        when(passwords.encode("Doctor@123")).thenReturn("encoded");
        when(users.save(any(User.class))).thenAnswer(call -> call.getArgument(0));
        when(doctors.save(any(DoctorProfile.class))).thenAnswer(call -> call.getArgument(0));

        service.requestAccount(new StaffRegisterRequest("Dr. New", "NEW@EXAMPLE.COM", "Doctor@123", null,
                "DOCTOR", "MED-123", "Medicine", "Cardiology"));

        var userCapture = org.mockito.ArgumentCaptor.forClass(User.class);
        var profileCapture = org.mockito.ArgumentCaptor.forClass(DoctorProfile.class);
        verify(users).save(userCapture.capture());
        verify(doctors).save(profileCapture.capture());
        User user = userCapture.getValue();
        DoctorProfile profile = profileCapture.getValue();
        assertThat(user.getEnabled()).isFalse();
        assertThat(user.getEmail()).isEqualTo("new@example.com");
        assertThat(user.getPassword()).isEqualTo("encoded");
        assertThat(profile.getAvailable()).isFalse();
        assertThat(profile.getLicenseNumber()).isEqualTo("MED-123");

        user.setId(10L);
        when(users.findById(10L)).thenReturn(Optional.of(user));
        when(doctors.findByUserId(10L)).thenReturn(Optional.of(profile));
        service.approve(10L);
        assertThat(user.getEnabled()).isTrue();
        assertThat(profile.getAvailable()).isTrue();
    }
}
