package com.medicore.service;

import com.medicore.dto.request.LoginRequest;
import com.medicore.dto.request.RegisterRequest;
import com.medicore.dto.response.AuthResponse;
import com.medicore.dto.response.UserProfileResponse;
import com.medicore.entity.PatientProfile;
import com.medicore.entity.Role;
import com.medicore.entity.User;
import com.medicore.exception.BadRequestException;
import com.medicore.repository.PatientProfileRepository;
import com.medicore.repository.RoleRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.JwtUtils;
import com.medicore.security.UserDetailsImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public AuthService(UserRepository u, RoleRepository r, PatientProfileRepository p,
                       PasswordEncoder pe, AuthenticationManager am, JwtUtils j) {
        this.userRepository=u; this.roleRepository=r; this.patientProfileRepository=p;
        this.passwordEncoder=pe; this.authenticationManager=am; this.jwtUtils=j;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("An account with this email already exists");
        }
        Role patientRole = roleRepository.findByName(Role.RoleName.ROLE_PATIENT)
                .orElseThrow(() -> new RuntimeException("ROLE_PATIENT not found — run seed data"));

        User user = User.builder()
                .fullName(req.getFullName())
                .email(email)
                .password(passwordEncoder.encode(req.getPassword()))
                .phone(req.getPhone())
                .roles(Set.of(patientRole))
                .build();
        userRepository.save(user);

        PatientProfile profile = PatientProfile.builder()
                .user(user).dateOfBirth(req.getDateOfBirth()).build();
        patientProfileRepository.save(profile);

        log.info("New patient registered: {}", user.getEmail());
        String token = jwtUtils.generateTokenFromEmail(user.getEmail());
        return AuthResponse.builder().token(token).type("Bearer")
                .id(user.getId()).fullName(user.getFullName())
                .email(user.getEmail()).roles(List.of("ROLE_PATIENT")).build();
    }

    public AuthResponse login(LoginRequest req) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail().toLowerCase(), req.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        UserDetailsImpl ud = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = ud.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).collect(Collectors.toList());
        return AuthResponse.builder().token(jwt).type("Bearer")
                .id(ud.getId()).fullName(ud.getFullName()).email(ud.getUsername()).roles(roles).build();
    }

    public UserProfileResponse getCurrentUser(UserDetailsImpl cu) {
        User user = userRepository.findById(cu.getId())
                .orElseThrow(() -> new BadRequestException("User not found"));
        List<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name()).collect(Collectors.toList());
        return UserProfileResponse.builder()
                .id(user.getId()).fullName(user.getFullName()).email(user.getEmail())
                .phone(user.getPhone()).roles(roles).enabled(user.getEnabled())
                .createdAt(user.getCreatedAt()).build();
    }
}
