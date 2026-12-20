package com.medicore.controller;

import com.medicore.dto.request.*;
import com.medicore.dto.response.*;
import com.medicore.entity.Appointment;
import com.medicore.entity.Prescription;
import com.medicore.entity.TriageAssessment;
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
@RequestMapping("/api/doctors")
@Tag(name="Doctors")
public class DoctorController {
    private final DoctorService doctorService;
    private final TriageService triageService;
    private final AppointmentService appointmentService;
    private final NotificationService notificationService;
    private final PatientService patientService;
    private final AppointmentHistoryService appointmentHistoryService;

    public DoctorController(DoctorService d, TriageService t, AppointmentService a, NotificationService n,
                            PatientService p, AppointmentHistoryService history) {
        this.doctorService=d; this.triageService=t; this.appointmentService=a; this.notificationService=n; this.patientService=p;
        this.appointmentHistoryService=history;
    }

    @GetMapping
    @Operation(summary="List all doctors")
    public ResponseEntity<ApiResponse<List<DoctorProfileResponse>>> getAllDoctors() {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getAllDoctors()));
    }

    @GetMapping("/{id}")
    @Operation(summary="Get doctor by user ID")
    public ResponseEntity<ApiResponse<DoctorProfileResponse>> getDoctorById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getDoctorById(id)));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary="My doctor profile")
    public ResponseEntity<ApiResponse<DoctorProfileResponse>> getMyProfile(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getMyProfile(me)));
    }

    @GetMapping("/me/dashboard")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary="Doctor dashboard statistics")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboard(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getDoctorDashboardStats(me)));
    }

    @GetMapping("/queue")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN')")
    @Operation(summary="Active patient queue in arrival order")
    public ResponseEntity<ApiResponse<List<QueueResponse>>> getQueue() {
        return ResponseEntity.ok(ApiResponse.success(triageService.getActiveQueue()));
    }

    @PutMapping("/queue/{id}/status")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN')")
    @Operation(summary="Update queue entry status")
    public ResponseEntity<ApiResponse<QueueResponse>> updateQueueStatus(
            @PathVariable Long id, @Valid @RequestBody QueueStatusUpdateRequest req,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.updateQueueStatus(id, req, me), "Queue updated"));
    }

    @GetMapping("/patients/{patientId}/triage")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN')")
    @Operation(summary="Patient triage history")
    public ResponseEntity<ApiResponse<List<TriageResponse>>> getPatientTriageHistory(
            @PathVariable Long patientId, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(triageService.getPatientTriageHistory(patientId, me)));
    }

    @GetMapping("/patients/lookup")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary="Find a patient by exact email to schedule a visit")
    public ResponseEntity<ApiResponse<PatientLookupResponse>> lookupPatient(@RequestParam String email) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.lookupPatient(email)));
    }

    @GetMapping("/patients/search")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary="Find active patients by part of their email address")
    public ResponseEntity<ApiResponse<List<PatientLookupResponse>>> searchPatients(@RequestParam String query) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.searchPatients(query)));
    }

    @PutMapping("/triage/{triageId}/override")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary="Override AI triage with clinical judgment")
    public ResponseEntity<ApiResponse<TriageResponse>> overrideTriage(
            @PathVariable Long triageId, @RequestParam String clinicianNote,
            @RequestParam(required=false) TriageAssessment.UrgencyLevel newLevel,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(
                doctorService.overrideTriageAssessment(triageId, clinicianNote, newLevel, me), "Assessment overridden"));
    }

    @GetMapping("/me/appointments")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary="My appointments")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getMyAppointments(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(appointmentService.getDoctorAppointments(me)));
    }

    @DeleteMapping("/me/appointments/{id}/history")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<String>> removeAppointmentFromHistory(@PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl me) {
        appointmentHistoryService.hideOne(id, me, true);
        return ResponseEntity.ok(ApiResponse.success("Appointment removed from your history"));
    }

    @DeleteMapping("/me/appointments/history")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<Integer>> clearAppointmentHistory(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(appointmentHistoryService.clearPast(me, true)));
    }

    @PostMapping("/me/appointments")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary="Schedule an appointment for a patient")
    public ResponseEntity<ApiResponse<AppointmentResponse>> bookForPatient(
            @Valid @RequestBody DoctorAppointmentRequest req, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(appointmentService.bookForPatient(req, me), "Appointment scheduled"));
    }

    @PutMapping("/appointments/{id}/status")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    @Operation(summary="Update appointment status")
    public ResponseEntity<ApiResponse<AppointmentResponse>> updateAppointmentStatus(
            @PathVariable Long id, @RequestParam Appointment.AppointmentStatus status,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(appointmentService.updateStatus(id, status, me)));
    }

    @PostMapping("/consultations")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary="Add consultation note")
    public ResponseEntity<ApiResponse<ConsultationNoteResponse>> addNote(
            @Valid @RequestBody ConsultationNoteRequest req, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.addConsultationNote(req, me), "Note saved"));
    }

    @GetMapping("/patients/{patientId}/consultations")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    @Operation(summary="Get consultation notes for a patient")
    public ResponseEntity<ApiResponse<List<ConsultationNoteResponse>>> getPatientNotes(
            @PathVariable Long patientId, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getPatientNotes(patientId, me)));
    }

    @GetMapping("/me/consultations")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary="Consultation notes written by the signed-in doctor")
    public ResponseEntity<ApiResponse<List<ConsultationNoteResponse>>> getMyNotes(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getMyNotes(me)));
    }

    @DeleteMapping("/me/consultations/{id}/history")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<String>> removeNoteFromHistory(@PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl me) {
        doctorService.hideNoteFromMyHistory(id, me);
        return ResponseEntity.ok(ApiResponse.success("Note removed from your history"));
    }

    @DeleteMapping("/me/consultations/history")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<Integer>> clearNoteHistory(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.clearMyNoteHistory(me)));
    }

    @PostMapping("/prescriptions")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary="Create a prescription")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> createPrescription(
            @Valid @RequestBody PrescriptionRequest req, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.createPrescription(req, me), "Prescription created"));
    }

    @GetMapping("/patients/{patientId}/prescriptions")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN')")
    @Operation(summary="Get prescriptions for a patient")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getPatientPrescriptions(
            @PathVariable Long patientId, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getPatientPrescriptions(patientId, me)));
    }

    @GetMapping("/me/prescriptions")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary="Prescriptions issued by the signed-in doctor")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getMyPrescriptions(
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.getMyPrescriptions(me)));
    }

    @DeleteMapping("/me/prescriptions/{id}/history")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<String>> removePrescriptionFromHistory(@PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl me) {
        doctorService.hidePrescriptionFromMyHistory(id, me);
        return ResponseEntity.ok(ApiResponse.success("Prescription removed from your history"));
    }

    @DeleteMapping("/me/prescriptions/history")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<Integer>> clearPrescriptionHistory(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.clearMyPrescriptionHistory(me)));
    }

    @PutMapping("/prescriptions/{id}/status")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary="Activate or cancel a prescription issued by the signed-in doctor")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> updatePrescriptionStatus(
            @PathVariable Long id, @RequestParam Prescription.PrescriptionStatus status,
            @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(doctorService.updatePrescriptionStatus(id, status, me), "Prescription updated"));
    }

    @GetMapping("/patients/{patientId}")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE','ADMIN')")
    @Operation(summary="Get patient profile (staff view)")
    public ResponseEntity<ApiResponse<PatientProfileResponse>> getPatient(
            @PathVariable Long patientId, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(patientService.getPatientById(patientId, me)));
    }

    @GetMapping("/me/notifications")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary="My notifications")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications(@AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.getMyNotifications(me)));
    }

    @PutMapping("/me/notifications/{id}/read")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<NotificationResponse>> markRead(
            @PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl me) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.markAsRead(id, me)));
    }
}
