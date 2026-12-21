package com.medicore.service;

import com.medicore.dto.request.LoginRequest;
import com.medicore.dto.request.RegisterRequest;
import com.medicore.dto.request.UpdateAccountProfileRequest;
import com.medicore.dto.request.ChangePasswordRequest;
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
import java.time.LocalDate;
import java.util.Set;
import java.util.Base64;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final Pattern AVATAR = Pattern.compile("^data:image/(png|jpeg);base64,([A-Za-z0-9+/]+={0,2})$");
    private static final int MAX_AVATAR_BYTES = 1024 * 1024;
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
        userRepository.findByEmail(req.getEmail().trim().toLowerCase()).ifPresent(user -> {
            if (user.getDeletedAt() != null)
                throw new BadRequestException("This account has been deleted and can no longer sign in.");
            if (user.getRestrictedAt() != null)
                throw new BadRequestException("This account is restricted. Contact your hospital support desk.");
            if (!Boolean.TRUE.equals(user.getEnabled()))
                throw new BadRequestException("This account is awaiting administrator approval.");
        });
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail().toLowerCase(), req.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        UserDetailsImpl ud = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = ud.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).collect(Collectors.toList());
        return AuthResponse.builder().token(jwt).type("Bearer")
                .id(ud.getId()).fullName(ud.getFullName()).email(ud.getUsername())
                .avatarDataUrl(userRepository.findById(ud.getId()).map(User::getAvatarDataUrl).orElse(null))
                .roles(roles).build();
    }

    public UserProfileResponse getCurrentUser(UserDetailsImpl cu) {
        User user = userRepository.findById(cu.getId())
                .orElseThrow(() -> new BadRequestException("User not found"));
        List<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name()).collect(Collectors.toList());
        return UserProfileResponse.builder()
                .id(user.getId()).fullName(user.getFullName()).email(user.getEmail())
                .phone(user.getPhone()).avatarDataUrl(user.getAvatarDataUrl())
                .roles(roles).enabled(user.getEnabled())
                .createdAt(user.getCreatedAt()).build();
    }

    @Transactional
    public UserProfileResponse updateCurrentUser(UserDetailsImpl currentUser, UpdateAccountProfileRequest request) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new BadRequestException("User not found"));
        String name = request.fullName().trim();
        if (name.length() < 2) throw new BadRequestException("Enter a name with at least two characters");
        if (request.dateOfBirth() != null) {
            if (!request.dateOfBirth().isBefore(LocalDate.now()))
                throw new BadRequestException("Date of birth must be in the past");
            boolean patient = currentUser.getAuthorities().stream()
                    .anyMatch(authority -> authority.getAuthority().equals("ROLE_PATIENT"));
            if (!patient) throw new BadRequestException("Only patients can update a date of birth");
        }
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (!email.equals(user.getEmail())) {
            if (request.currentPassword() == null || !passwordEncoder.matches(request.currentPassword(), user.getPassword()))
                throw new BadRequestException("Enter your current password to change your email");
            if (userRepository.existsByEmail(email))
                throw new BadRequestException("An account with this email already exists");
            user.setEmail(email);
        }
        user.setFullName(name);
        user.setPhone(request.phone() == null || request.phone().isBlank() ? null : request.phone());
        if (request.dateOfBirth() != null) {
            PatientProfile profile = patientProfileRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new BadRequestException("Patient profile not found"));
            profile.setDateOfBirth(request.dateOfBirth());
            patientProfileRepository.save(profile);
        }
        userRepository.save(user);
        return getCurrentUser(currentUser);
    }

    @Transactional
    public void changePassword(UserDetailsImpl currentUser, ChangePasswordRequest request) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new BadRequestException("User not found"));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword()))
            throw new BadRequestException("Current password is incorrect");
        if (passwordEncoder.matches(request.newPassword(), user.getPassword()))
            throw new BadRequestException("Choose a different new password");
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Transactional
    public UserProfileResponse updateAvatar(UserDetailsImpl currentUser, String dataUrl) {
        Matcher match = dataUrl == null ? null : AVATAR.matcher(dataUrl);
        if (match == null || !match.matches() || dataUrl.length() > 1_500_000) {
            throw new BadRequestException("Choose a PNG or JPEG image under 1 MB");
        }
        byte[] bytes;
        try { bytes = Base64.getDecoder().decode(match.group(2)); }
        catch (IllegalArgumentException ex) { throw new BadRequestException("Choose a valid PNG or JPEG image"); }
        if (bytes.length == 0 || bytes.length > MAX_AVATAR_BYTES || !matchesImageSignature(match.group(1), bytes)) {
            throw new BadRequestException("Choose a PNG or JPEG image under 1 MB");
        }
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new BadRequestException("User not found"));
        user.setAvatarDataUrl(dataUrl);
        userRepository.save(user);
        return getCurrentUser(currentUser);
    }

    @Transactional
    public UserProfileResponse removeAvatar(UserDetailsImpl currentUser) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new BadRequestException("User not found"));
        user.setAvatarDataUrl(null);
        userRepository.save(user);
        return getCurrentUser(currentUser);
    }

    private boolean matchesImageSignature(String type, byte[] bytes) {
        if ("png".equals(type)) return bytes.length >= 8 && bytes[0] == (byte) 0x89
                && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G'
                && bytes[4] == 13 && bytes[5] == 10 && bytes[6] == 26 && bytes[7] == 10;
        return bytes.length >= 3 && bytes[0] == (byte) 0xff && bytes[1] == (byte) 0xd8 && bytes[2] == (byte) 0xff;
    }
}
