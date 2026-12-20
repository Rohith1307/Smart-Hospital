package com.medicore.service;

import com.medicore.dto.request.UpdatePatientProfileRequest;
import com.medicore.dto.response.*;
import com.medicore.entity.*;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.exception.BadRequestException;
import com.medicore.repository.*;
import com.medicore.security.UserDetailsImpl;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

@Service
public class PatientService {
    private final UserRepository userRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final TriageAssessmentRepository triageAssessmentRepository;
    private final NotificationRepository notificationRepository;
    private final ConsultationNoteRepository consultationNoteRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PatientQueueRepository queueRepository;

    public PatientService(UserRepository u, PatientProfileRepository pp, AppointmentRepository a,
                          TriageAssessmentRepository t, NotificationRepository n,
                          ConsultationNoteRepository notes, PrescriptionRepository prescriptions,
                          PatientQueueRepository queue) {
        this.userRepository=u; this.patientProfileRepository=pp; this.appointmentRepository=a;
        this.triageAssessmentRepository=t; this.notificationRepository=n;
        this.consultationNoteRepository=notes; this.prescriptionRepository=prescriptions;
        this.queueRepository=queue;
    }

    @Transactional(readOnly=true)
    public PatientProfileResponse getMyProfile(UserDetailsImpl cu) {
        User user = userRepository.findById(cu.getId()).orElseThrow(() -> new ResourceNotFoundException("User","id",cu.getId()));
        PatientProfile p = patientProfileRepository.findByUserId(user.getId()).orElseThrow(() -> new ResourceNotFoundException("PatientProfile","userId",user.getId()));
        return toResponse(user, p);
    }

    @Transactional(readOnly=true)
    public PatientProfileResponse getPatientById(Long patientId, UserDetailsImpl viewer) {
        requirePatientAccess(patientId, viewer);
        User user = userRepository.findById(patientId).orElseThrow(() -> new ResourceNotFoundException("Patient","id",patientId));
        PatientProfile p = patientProfileRepository.findByUserId(patientId).orElseThrow(() -> new ResourceNotFoundException("PatientProfile","userId",patientId));
        return toResponse(user, p);
    }

    public void requirePatientAccess(Long patientId, UserDetailsImpl viewer) {
        boolean isSelf = viewer.getId().equals(patientId);
        boolean isDoctorOrAdmin = viewer.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("ROLE_DOCTOR") || a.getAuthority().equals("ROLE_ADMIN"));
        if (isSelf || isDoctorOrAdmin) return;
        boolean isNurse = viewer.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_NURSE"));
        boolean isAssigned = isNurse && queueRepository.existsByPatientIdAndAssignedNurseIdAndStatusIn(
                patientId, viewer.getId(), Arrays.asList(PatientQueue.QueueStatus.WAITING,
                        PatientQueue.QueueStatus.CALLED, PatientQueue.QueueStatus.IN_PROGRESS));
        boolean caredForPatient = isNurse && queueRepository
                .existsByPatientIdAndAssignedNurseIdAndNursingCompletedAtIsNotNull(patientId, viewer.getId());
        if (!isAssigned && !caredForPatient)
            throw new AccessDeniedException("Access to this patient requires an assignment or completed nursing care");
    }

    public void requirePatientAccount(User user) {
        if (user.getRoles().stream().noneMatch(role -> role.getName() == Role.RoleName.ROLE_PATIENT)) {
            throw new BadRequestException("Select a patient account");
        }
    }

    @Transactional
    public PatientProfileResponse updateProfile(UserDetailsImpl cu, UpdatePatientProfileRequest req) {
        User user = userRepository.findById(cu.getId()).orElseThrow(() -> new ResourceNotFoundException("User","id",cu.getId()));
        PatientProfile p = patientProfileRepository.findByUserId(user.getId()).orElseThrow(() -> new ResourceNotFoundException("PatientProfile","userId",user.getId()));
        if (req.getFullName()!=null) user.setFullName(req.getFullName().trim());
        if (req.getPhone()!=null) user.setPhone(req.getPhone().isBlank() ? null : req.getPhone());
        if (req.getDateOfBirth()!=null) p.setDateOfBirth(req.getDateOfBirth());
        if (req.getGender()!=null) p.setGender(req.getGender());
        if (req.getBloodType()!=null) p.setBloodType(req.getBloodType());
        if (req.getAddress()!=null) p.setAddress(req.getAddress());
        if (req.getEmergencyContactName()!=null) p.setEmergencyContactName(req.getEmergencyContactName());
        if (req.getEmergencyContactPhone()!=null) p.setEmergencyContactPhone(req.getEmergencyContactPhone());
        if (req.getAllergies()!=null) p.setAllergies(req.getAllergies());
        if (req.getCurrentMedications()!=null) p.setCurrentMedications(req.getCurrentMedications());
        if (req.getMedicalHistory()!=null) p.setMedicalHistory(req.getMedicalHistory());
        userRepository.save(user); patientProfileRepository.save(p);
        return toResponse(user, p);
    }

    @Transactional(readOnly=true)
    public List<AppointmentResponse> getMyAppointments(UserDetailsImpl cu) {
        return appointmentRepository.findByPatientIdAndHiddenFromPatientAtIsNullOrderByAppointmentDateTimeDesc(cu.getId())
                .stream().map(this::toAppointmentResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly=true)
    public List<TriageResponse> getMyTriageHistory(UserDetailsImpl cu) {
        return triageAssessmentRepository.findByPatientIdOrderByCreatedAtDesc(cu.getId())
                .stream().map(this::toTriageResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly=true)
    public List<ConsultationNoteResponse> getMyConsultationNotes(UserDetailsImpl cu) {
        return consultationNoteRepository.findByPatientIdAndIsPrivateFalseAndHiddenFromPatientAtIsNullOrderByCreatedAtDesc(cu.getId())
                .stream().map(note -> ConsultationNoteResponse.builder()
                        .id(note.getId()).patientId(cu.getId())
                        .doctorId(note.getDoctor().getId()).doctorName(note.getDoctor().getFullName())
                        .appointmentId(note.getAppointment()!=null?note.getAppointment().getId():null)
                        .subjective(note.getSubjective()).objective(note.getObjective())
                        .assessment(note.getAssessment()).plan(note.getPlan())
                        .diagnosis(note.getDiagnosis()).followUpInstructions(note.getFollowUpInstructions())
                        .isPrivate(false).createdAt(note.getCreatedAt()).updatedAt(note.getUpdatedAt())
                        .build()).collect(Collectors.toList());
    }

    @Transactional(readOnly=true)
    public List<PrescriptionResponse> getMyPrescriptions(UserDetailsImpl cu) {
        return prescriptionRepository.findByPatientIdAndHiddenFromPatientAtIsNullOrderByCreatedAtDesc(cu.getId())
                .stream().map(rx -> PrescriptionResponse.builder()
                        .id(rx.getId()).patientId(cu.getId())
                        .doctorId(rx.getDoctor().getId()).doctorName(rx.getDoctor().getFullName())
                        .medicationName(rx.getMedicationName()).dosage(rx.getDosage())
                        .frequency(rx.getFrequency()).duration(rx.getDuration())
                        .instructions(rx.getInstructions()).prescribedDate(rx.getPrescribedDate())
                        .expiryDate(rx.getExpiryDate()).status(rx.getStatus())
                        .notes(rx.getNotes()).createdAt(rx.getCreatedAt())
                        .build()).collect(Collectors.toList());
    }

    @Transactional(readOnly=true)
    public DashboardStatsResponse getPatientDashboardStats(UserDetailsImpl cu) {
        long upcoming = appointmentRepository.findByPatientIdAndStatus(cu.getId(), Appointment.AppointmentStatus.SCHEDULED).size();
        long triageCount = triageAssessmentRepository.findByPatientIdOrderByCreatedAtDesc(cu.getId()).size();
        long unread = notificationRepository.countByUserIdAndIsReadFalse(cu.getId());
        return DashboardStatsResponse.builder().upcomingAppointments(upcoming)
                .totalTriageSubmissions(triageCount).unreadNotifications(unread).build();
    }

    public PatientProfileResponse toResponse(User user, PatientProfile p) {
        return PatientProfileResponse.builder().id(p.getId()).userId(user.getId())
                .fullName(user.getFullName()).email(user.getEmail()).phone(user.getPhone())
                .dateOfBirth(p.getDateOfBirth()).gender(p.getGender()).bloodType(p.getBloodType())
                .address(p.getAddress()).emergencyContactName(p.getEmergencyContactName())
                .emergencyContactPhone(p.getEmergencyContactPhone()).allergies(p.getAllergies())
                .currentMedications(p.getCurrentMedications()).medicalHistory(p.getMedicalHistory())
                .createdAt(p.getCreatedAt()).build();
    }

    public AppointmentResponse toAppointmentResponse(Appointment a) {
        return AppointmentResponse.builder().id(a.getId())
                .patientId(a.getPatient().getId()).patientName(a.getPatient().getFullName())
                .doctorId(a.getDoctor()!=null?a.getDoctor().getId():null)
                .doctorName(a.getDoctor()!=null?a.getDoctor().getFullName():null)
                .appointmentDateTime(a.getAppointmentDateTime()).specialty(a.getSpecialty())
                .reason(a.getReason()).status(a.getStatus()).notes(a.getNotes())
                .createdAt(a.getCreatedAt()).build();
    }

    public TriageResponse toTriageResponse(TriageAssessment t) {
        List<String> factors = t.getRiskFactors()!=null ? List.of(t.getRiskFactors().split("\\|\\|")) : List.of();
        return TriageResponse.builder().id(t.getId()).patientId(t.getPatient().getId())
                .patientName(t.getPatient().getFullName()).primarySymptom(t.getPrimarySymptom())
                .symptomDescription(t.getSymptomDescription()).symptomDuration(t.getSymptomDuration())
                .severityScore(t.getSeverityScore()).age(t.getAge()).temperature(t.getTemperature())
                .heartRate(t.getHeartRate()).bloodPressure(t.getBloodPressure())
                .oxygenSaturation(t.getOxygenSaturation()).respiratoryRate(t.getRespiratoryRate())
                .urgencyLevel(t.getUrgencyLevel()).riskScore(t.getRiskScore()).scoreType(t.getScoreType())
                .recommendedSpecialty(t.getRecommendedSpecialty()).riskFactors(factors)
                .recommendedAction(t.getRecommendedAction()).requiresHumanReview(t.getRequiresHumanReview())
                .modelVersion(t.getModelVersion()).status(t.getStatus())
                .clinicianOverrideNote(t.getClinicianOverrideNote())
                .reviewedByName(t.getReviewedBy()!=null?t.getReviewedBy().getFullName():null)
                .createdAt(t.getCreatedAt()).reviewedAt(t.getReviewedAt()).build();
    }
}
