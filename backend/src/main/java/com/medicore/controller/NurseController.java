package com.medicore.controller;

import com.medicore.dto.request.VitalSignsRequest;
import com.medicore.dto.response.*;
import com.medicore.security.UserDetailsImpl;
import com.medicore.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/nurses")
@Tag(name="Nurses")
public class NurseController {
    private final NurseService nurseService;
    private final PatientService patientService;
    private final NotificationService notificationService;

    public NurseController(NurseService n, PatientService p, NotificationService ns) {
        this.nurseService=n; this.patientService=p; this.notificationService=ns;
    }

    @GetMapping("/me/dashboard")
    @PreAuthorize("hasRole('NURSE')")
    @Operation(summary="Nurse dashboard statistics")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboard(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(nurseService.getNurseDashboardStats(me)));
    }

    @GetMapping("/me/assignments")
    @PreAuthorize("hasRole('NURSE')")
    @Operation(summary="My active patient assignments")
    public ResponseEntity<ApiResponse<List<QueueResponse>>> getAssignments(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(nurseService.getMyAssignments(me)));
    }

    @GetMapping("/me/completed-patients")
    @PreAuthorize("hasRole('NURSE')")
    @Operation(summary="Patients for whom I completed nursing care")
    public ResponseEntity<ApiResponse<List<NursePatientHistoryResponse>>> getCompletedPatients(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(nurseService.getMyCompletedPatients(me)));
    }

    @GetMapping("/me/appointments")
    @PreAuthorize("hasRole('NURSE')")
    @Operation(summary="Upcoming appointments for my active patients")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getAppointments(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(nurseService.getMyAppointments(me)));
    }

    @PutMapping("/queue/{id}/claim")
    @PreAuthorize("hasRole('NURSE')")
    @Operation(summary="Claim an active patient queue entry")
    public ResponseEntity<ApiResponse<QueueResponse>> claimQueueEntry(
            @PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(nurseService.claimQueueEntry(id, me), "Patient assigned"));
    }

    @PutMapping("/queue/{id}/release")
    @PreAuthorize("hasRole('NURSE')")
    @Operation(summary="Release my patient queue assignment")
    public ResponseEntity<ApiResponse<QueueResponse>> releaseQueueEntry(
            @PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(nurseService.releaseQueueEntry(id, me), "Assignment released"));
    }

    @PutMapping("/queue/{id}/complete-nursing")
    @PreAuthorize("hasRole('NURSE')")
    @Operation(summary="Finish nursing care for my assigned queue entry")
    public ResponseEntity<ApiResponse<QueueResponse>> completeNursingCare(
            @PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(nurseService.completeNursingCare(id, me), "Nursing care completed"));
    }

    @PostMapping("/vitals")
    @PreAuthorize("hasAnyRole('NURSE','DOCTOR','ADMIN')")
    @Operation(summary="Record vital signs for a patient")
    public ResponseEntity<ApiResponse<VitalSignsResponse>> recordVitals(
            @Valid @RequestBody VitalSignsRequest req, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(nurseService.recordVitals(req, me), "Vitals recorded"));
    }

    @GetMapping("/patients/{patientId}/vitals")
    @PreAuthorize("hasAnyRole('NURSE','DOCTOR','ADMIN')")
    @Operation(summary="Get vital sign history for a patient")
    public ResponseEntity<ApiResponse<List<VitalSignsResponse>>> getVitals(
            @PathVariable Long patientId, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(nurseService.getPatientVitals(patientId, me)));
    }

    @GetMapping("/patients/{patientId}")
    @PreAuthorize("hasAnyRole('NURSE','DOCTOR','ADMIN')")
    @Operation(summary="Get patient profile")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> getPatient(
            @PathVariable Long patientId, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientById(patientId, me)));
    }

    @GetMapping("/me/notifications")
    @PreAuthorize("hasRole('NURSE')")
    @Operation(summary="My notifications")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.getMyNotifications(me)));
    }

    @PutMapping("/me/notifications/{id}/read")
    @PreAuthorize("hasRole('NURSE')")
    public ResponseEntity<ApiResponse<NotificationResponse>> markRead(
            @PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.markAsRead(id, me)));
    }
}
