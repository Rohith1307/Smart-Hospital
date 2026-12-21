package com.medicore.controller;

import com.medicore.dto.request.LoginRequest;
import com.medicore.dto.request.RegisterRequest;
import com.medicore.dto.request.StaffRegisterRequest;
import com.medicore.dto.request.UpdateAvatarRequest;
import com.medicore.dto.request.DeleteAccountRequest;
import com.medicore.dto.request.UpdateAccountProfileRequest;
import com.medicore.dto.request.ChangePasswordRequest;
import com.medicore.dto.response.ApiResponse;
import com.medicore.dto.response.AuthResponse;
import com.medicore.dto.response.UserProfileResponse;
import com.medicore.security.UserDetailsImpl;
import com.medicore.service.AuthService;
import com.medicore.service.AccountService;
import com.medicore.service.StaffAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name="Authentication")
public class AuthController {
    private final AuthService authService;
    private final StaffAccountService staffAccountService;
    private final AccountService accountService;
    public AuthController(AuthService authService, StaffAccountService staffAccountService,
                          AccountService accountService) {
        this.authService = authService; this.staffAccountService = staffAccountService;
        this.accountService = accountService;
    }

    @PostMapping("/register")
    @Operation(summary="Register a new patient account")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.ok(ApiResponse.success(authService.register(req), "Registration successful"));
    }

    @PostMapping("/staff/register")
    @Operation(summary="Request a doctor or nurse account pending administrator approval")
    public ResponseEntity<ApiResponse<String>> registerStaff(@Valid @RequestBody StaffRegisterRequest req) {
        staffAccountService.requestAccount(req);
        return ResponseEntity.ok(ApiResponse.success("Your account request is awaiting administrator approval"));
    }

    @PostMapping("/login")
    @Operation(summary="Login with email and password")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(ApiResponse.success(authService.login(req), "Login successful"));
    }

    @GetMapping("/me")
    @Operation(summary="Get current authenticated user profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUser(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        return ResponseEntity.ok(ApiResponse.success(authService.getCurrentUser(currentUser)));
    }

    @PutMapping("/me")
    @Operation(summary="Update my account information and patient date of birth")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateCurrentUser(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @Valid @RequestBody UpdateAccountProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.updateCurrentUser(currentUser, request), "Profile updated"));
    }

    @PutMapping("/me/password")
    @Operation(summary="Change my password after confirming the current password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(currentUser, request);
        return ResponseEntity.ok(ApiResponse.success("Password updated"));
    }

    @DeleteMapping("/me")
    @Operation(summary="Delete my patient, doctor, or nurse account after password confirmation")
    public ResponseEntity<ApiResponse<String>> deleteCurrentUser(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @Valid @RequestBody DeleteAccountRequest request) {
        accountService.deleteOwnAccount(currentUser, request);
        return ResponseEntity.ok(ApiResponse.success("Account deleted"));
    }

    @PutMapping("/me/avatar")
    @Operation(summary="Update my profile image")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateAvatar(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @Valid @RequestBody UpdateAvatarRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.updateAvatar(currentUser, request.getImageDataUrl())));
    }

    @DeleteMapping("/me/avatar")
    @Operation(summary="Remove my profile image")
    public ResponseEntity<ApiResponse<UserProfileResponse>> removeAvatar(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        return ResponseEntity.ok(ApiResponse.success(authService.removeAvatar(currentUser)));
    }
}
