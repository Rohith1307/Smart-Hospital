package com.medicore.controller;

import com.medicore.dto.request.AppointmentRequest;
import com.medicore.dto.request.TriageRequest;
import com.medicore.dto.request.UpdatePatientProfileRequest;
import com.medicore.dto.response.*;
import com.medicore.security.UserDetailsImpl;
import com.medicore.service.AppointmentService;
import com.medicore.service.NotificationService;
import com.medicore.service.PatientService;
import com.medicore.service.TriageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@Tag(name = "Patients", description = "Patient profile, triage, appointments, and records")
public class PatientController {

    private final PatientService     patientService;
    private final TriageService      triageService;
    private final AppointmentService appointmentService;
    private final NotificationService notificationService;

    // ---- Profile ----

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get my patient profile")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> getMyProfile(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getMyProfile(me)));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Update my patient profile")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> updateProfile(
            @AuthenticationPrincipal UserDetailsImpl me,
            @Valid @RequestBody UpdatePatientProfileRequest req) {
        return ResponseEntity.ok(ApiResponse.success(patientService.updateProfile(me, req), "Profile updated"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN') or #id == authentication.principal.id")
    @Operation(summary = "Get patient by ID (staff or self)")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> getPatientById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl viewer) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientById(id, viewer)));
    }

    @GetMapping("/me/dashboard")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Patient dashboard statistics")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboard(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientDashboardStats(me)));
    }

    // ---- Triage ----

    @PostMapping("/me/triage")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Submit symptom intake for AI triage assessment")
    public ResponseEntity<ApiResponse<TriageResponse>> submitTriage(
            @AuthenticationPrincipal UserDetailsImpl me,
            @Valid @RequestBody TriageRequest req) {
        return ResponseEntity.ok(ApiResponse.success(
                triageService.submitAssessment(req, me),
                "Assessment submitted. A clinician will review shortly."));
    }

    @GetMapping("/me/triage")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "My triage assessment history")
    public ResponseEntity<ApiResponse<List<TriageResponse>>> getMyTriageHistory(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getMyTriageHistory(me)));
    }

    // ---- Appointments ----

    @PostMapping("/me/appointments")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Book an appointment")
    public ResponseEntity<ApiResponse<AppointmentResponse>> bookAppointment(
            @AuthenticationPrincipal UserDetailsImpl me,
            @Valid @RequestBody AppointmentRequest req) {
        return ResponseEntity.ok(ApiResponse.success(
                appointmentService.bookAppointment(req, me), "Appointment booked"));
    }

    @GetMapping("/me/appointments")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "My appointments")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getMyAppointments(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getMyAppointments(me)));
    }

    // ---- Notifications ----

    @GetMapping("/me/notifications")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "My notifications")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.getMyNotifications(me)));
    }

    @PutMapping("/me/notifications/{id}/read")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Mark notification as read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markRead(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.markAsRead(id, me)));
    }
}
