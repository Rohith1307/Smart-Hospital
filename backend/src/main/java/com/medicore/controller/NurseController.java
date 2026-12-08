package com.medicore.controller;

import com.medicore.dto.request.VitalSignsRequest;
import com.medicore.dto.response.*;
import com.medicore.security.UserDetailsImpl;
import com.medicore.service.NotificationService;
import com.medicore.service.NurseService;
import com.medicore.service.PatientService;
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
@RequestMapping("/api/nurses")
@RequiredArgsConstructor
@Tag(name = "Nurses", description = "Nurse vitals recording and patient intake")
public class NurseController {

    private final NurseService        nurseService;
    private final PatientService      patientService;
    private final NotificationService notificationService;

    @GetMapping("/me/dashboard")
    @PreAuthorize("hasRole('NURSE')")
    @Operation(summary = "Nurse dashboard statistics")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboard(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(nurseService.getNurseDashboardStats(me)));
    }

    @PostMapping("/vitals")
    @PreAuthorize("hasAnyRole('NURSE','DOCTOR','ADMIN')")
    @Operation(summary = "Record vital signs for a patient")
    public ResponseEntity<ApiResponse<VitalSignsResponse>> recordVitals(
            @Valid @RequestBody VitalSignsRequest req,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(
                nurseService.recordVitals(req, me), "Vitals recorded"));
    }

    @GetMapping("/patients/{patientId}/vitals")
    @PreAuthorize("hasAnyRole('NURSE','DOCTOR','ADMIN')")
    @Operation(summary = "Get vital sign history for a patient")
    public ResponseEntity<ApiResponse<List<VitalSignsResponse>>> getVitals(
            @PathVariable Long patientId) {
        return ResponseEntity.ok(ApiResponse.success(nurseService.getPatientVitals(patientId)));
    }

    @GetMapping("/patients/{patientId}")
    @PreAuthorize("hasAnyRole('NURSE','DOCTOR','ADMIN')")
    @Operation(summary = "Get patient profile")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> getPatient(
            @PathVariable Long patientId,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientById(patientId, me)));
    }

    @GetMapping("/me/notifications")
    @PreAuthorize("hasRole('NURSE')")
    @Operation(summary = "My notifications")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.getMyNotifications(me)));
    }

    @PutMapping("/me/notifications/{id}/read")
    @PreAuthorize("hasRole('NURSE')")
    public ResponseEntity<ApiResponse<NotificationResponse>> markRead(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.markAsRead(id, me)));
    }
}
