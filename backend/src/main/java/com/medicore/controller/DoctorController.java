package com.medicore.controller;

import com.medicore.dto.request.ConsultationNoteRequest;
import com.medicore.dto.request.PrescriptionRequest;
import com.medicore.dto.request.QueueStatusUpdateRequest;
import com.medicore.dto.response.*;
import com.medicore.entity.Appointment;
import com.medicore.entity.TriageAssessment;
import com.medicore.security.UserDetailsImpl;
import com.medicore.service.*;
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
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctors", description = "Doctor profiles, queue, consultations, and prescriptions")
public class DoctorController {

    private final DoctorService      doctorService;
    private final TriageService      triageService;
    private final AppointmentService appointmentService;
    private final NotificationService notificationService;
    private final PatientService     patientService;

    // ---- Directory (accessible to all authenticated users) ----

    @GetMapping
    @Operation(summary = "List all doctors")
    public ResponseEntity<ApiResponse<List<DoctorProfileResponse>>> getAllDoctors() {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getAllDoctors()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get doctor by user ID")
    public ResponseEntity<ApiResponse<DoctorProfileResponse>> getDoctorById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getDoctorById(id)));
    }

    // ---- Doctor-only endpoints ----

    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "My doctor profile")
    public ResponseEntity<ApiResponse<DoctorProfileResponse>> getMyProfile(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getMyProfile(me)));
    }

    @GetMapping("/me/dashboard")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Doctor dashboard statistics")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboard(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getDoctorDashboardStats(me)));
    }

    // ---- Patient queue ----

    @GetMapping("/queue")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN')")
    @Operation(summary = "Active patient priority queue")
    public ResponseEntity<ApiResponse<List<QueueResponse>>> getQueue() {
        return ResponseEntity.ok(ApiResponse.success(triageService.getActiveQueue()));
    }

    @PutMapping("/queue/{id}/status")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN')")
    @Operation(summary = "Update queue entry status")
    public ResponseEntity<ApiResponse<QueueResponse>> updateQueueStatus(
            @PathVariable Long id,
            @Valid @RequestBody QueueStatusUpdateRequest req,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(
                doctorService.updateQueueStatus(id, req, me), "Queue updated"));
    }

    // ---- Triage ----

    @GetMapping("/patients/{patientId}/triage")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN')")
    @Operation(summary = "Patient triage history")
    public ResponseEntity<ApiResponse<List<TriageResponse>>> getPatientTriageHistory(
            @PathVariable Long patientId,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(
                triageService.getPatientTriageHistory(patientId, me)));
    }

    @PutMapping("/triage/{triageId}/override")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Override AI triage assessment with clinical judgment")
    public ResponseEntity<ApiResponse<TriageResponse>> overrideTriage(
            @PathVariable Long triageId,
            @RequestParam String clinicianNote,
            @RequestParam(required = false) TriageAssessment.UrgencyLevel newLevel,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(
                doctorService.overrideTriageAssessment(triageId, clinicianNote, newLevel, me),
                "Assessment overridden"));
    }

    // ---- Appointments ----

    @GetMapping("/me/appointments")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "My appointments")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getMyAppointments(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(appointmentService.getDoctorAppointments(me)));
    }

    @PutMapping("/appointments/{id}/status")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    @Operation(summary = "Update appointment status")
    public ResponseEntity<ApiResponse<AppointmentResponse>> updateAppointmentStatus(
            @PathVariable Long id,
            @RequestParam Appointment.AppointmentStatus status,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(
                appointmentService.updateStatus(id, status, me)));
    }

    // ---- Consultation notes ----

    @PostMapping("/consultations")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Add consultation note for a patient")
    public ResponseEntity<ApiResponse<ConsultationNoteResponse>> addNote(
            @Valid @RequestBody ConsultationNoteRequest req,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(
                doctorService.addConsultationNote(req, me), "Note saved"));
    }

    @GetMapping("/patients/{patientId}/consultations")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    @Operation(summary = "Get consultation notes for a patient")
    public ResponseEntity<ApiResponse<List<ConsultationNoteResponse>>> getPatientNotes(
            @PathVariable Long patientId,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getPatientNotes(patientId, me)));
    }

    // ---- Prescriptions ----

    @PostMapping("/prescriptions")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Create a prescription")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> createPrescription(
            @Valid @RequestBody PrescriptionRequest req,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(
                doctorService.createPrescription(req, me), "Prescription created"));
    }

    @GetMapping("/patients/{patientId}/prescriptions")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN')")
    @Operation(summary = "Get prescriptions for a patient")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getPatientPrescriptions(
            @PathVariable Long patientId) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getPatientPrescriptions(patientId)));
    }

    // ---- Patient records (doctor view) ----

    @GetMapping("/patients/{patientId}")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN')")
    @Operation(summary = "Get patient profile (staff view)")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> getPatient(
            @PathVariable Long patientId,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientById(patientId, me)));
    }

    // ---- Notifications ----

    @GetMapping("/me/notifications")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "My notifications")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.getMyNotifications(me)));
    }

    @PutMapping("/me/notifications/{id}/read")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Mark notification as read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markRead(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.markAsRead(id, me)));
    }
}
