package com.medicore.controller;

import com.medicore.dto.request.*;
import com.medicore.dto.response.*;
import com.medicore.security.UserDetailsImpl;
import com.medicore.service.*;
import com.medicore.integration.AiServiceClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/patients")
@Tag(name="Patients")
public class PatientController {
    private final PatientService patientService;
    private final TriageService triageService;
    private final AppointmentService appointmentService;
    private final NotificationService notificationService;
    private final AiServiceClient aiServiceClient;
    private final PatientHistoryService patientHistoryService;
    private final AppointmentHistoryService appointmentHistoryService;

    public PatientController(PatientService p, TriageService t, AppointmentService a, NotificationService n,
                             AiServiceClient ai, PatientHistoryService history, AppointmentHistoryService appointmentHistory) {
        this.patientService=p; this.triageService=t; this.appointmentService=a; this.notificationService=n;
        this.aiServiceClient=ai; this.patientHistoryService=history; this.appointmentHistoryService=appointmentHistory;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary="Get my patient profile")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> getMyProfile(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getMyProfile(me)));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary="Update my patient profile")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> updateProfile(
            @AuthenticationPrincipal UserDetailsImpl me,
            @Valid @RequestBody UpdatePatientProfileRequest req) {
        return ResponseEntity.ok(ApiResponse.success(patientService.updateProfile(me, req), "Profile updated"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN') or #id == authentication.principal.id")
    @Operation(summary="Get patient by ID")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> getPatientById(
            @PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl viewer) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientById(id, viewer)));
    }

    @GetMapping("/me/dashboard")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary="Patient dashboard statistics")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboard(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientDashboardStats(me)));
    }

    @PostMapping("/me/triage")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary="Submit symptom intake for AI triage assessment")
    public ResponseEntity<ApiResponse<TriageResponse>> submitTriage(
            @AuthenticationPrincipal UserDetailsImpl me,
            @Valid @RequestBody TriageRequest req) {
        return ResponseEntity.ok(ApiResponse.success(triageService.submitAssessment(req, me),
                "Assessment submitted. A clinician will review shortly."));
    }

    @PostMapping("/me/triage/guide")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary="Get a follow-up question for the symptom intake form")
    public ResponseEntity<ApiResponse<IntakeGuideResponse>> getIntakeGuide(
            @Valid @RequestBody IntakeGuideRequest req) {
        return ResponseEntity.ok(ApiResponse.success(aiServiceClient.getIntakeGuide(req)));
    }

    @GetMapping("/me/triage")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary="My triage assessment history")
    public ResponseEntity<ApiResponse<List<TriageResponse>>> getMyTriageHistory(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getMyTriageHistory(me)));
    }

    @GetMapping("/me/consultations")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary="My patient-visible consultation notes")
    public ResponseEntity<ApiResponse<List<ConsultationNoteResponse>>> getMyConsultations(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getMyConsultationNotes(me)));
    }

    @DeleteMapping("/me/consultations/{id}/history")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<String>> removeNoteFromHistory(@PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl me) {
        patientHistoryService.hideNote(id, me);
        return ResponseEntity.ok(ApiResponse.success("Note removed from your history"));
    }

    @DeleteMapping("/me/consultations/history")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<Integer>> clearNoteHistory(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientHistoryService.clearNotes(me)));
    }

    @GetMapping("/me/prescriptions")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary="My prescriptions")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getMyPrescriptions(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getMyPrescriptions(me)));
    }

    @DeleteMapping("/me/prescriptions/{id}/history")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<String>> removePrescriptionFromHistory(@PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl me) {
        patientHistoryService.hidePrescription(id, me);
        return ResponseEntity.ok(ApiResponse.success("Prescription removed from your history"));
    }

    @DeleteMapping("/me/prescriptions/history")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<Integer>> clearPrescriptionHistory(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientHistoryService.clearPrescriptions(me)));
    }

    @PostMapping("/me/appointments")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary="Book an appointment")
    public ResponseEntity<ApiResponse<AppointmentResponse>> bookAppointment(
            @AuthenticationPrincipal UserDetailsImpl me,
            @Valid @RequestBody AppointmentRequest req) {
        return ResponseEntity.ok(ApiResponse.success(appointmentService.bookAppointment(req, me), "Appointment booked"));
    }

    @GetMapping("/me/appointments")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary="My appointments")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getMyAppointments(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getMyAppointments(me)));
    }

    @DeleteMapping("/me/appointments/{id}/history")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<String>> removeAppointmentFromHistory(@PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl me) {
        appointmentHistoryService.hideOne(id, me, false);
        return ResponseEntity.ok(ApiResponse.success("Appointment removed from your history"));
    }

    @DeleteMapping("/me/appointments/history")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ApiResponse<Integer>> clearAppointmentHistory(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(appointmentHistoryService.clearPast(me, false)));
    }

    @GetMapping("/me/notifications")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary="My notifications")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.getMyNotifications(me)));
    }

    @PutMapping("/me/notifications/{id}/read")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary="Mark notification as read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markRead(
            @PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.markAsRead(id, me)));
    }
}
