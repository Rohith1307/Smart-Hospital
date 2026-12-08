package com.medicore.service;

import com.medicore.dto.request.UpdatePatientProfileRequest;
import com.medicore.dto.response.*;
import com.medicore.entity.*;
import com.medicore.exception.BadRequestException;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.repository.*;
import com.medicore.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final UserRepository userRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final TriageAssessmentRepository triageAssessmentRepository;
    private final VitalSignsRepository vitalSignsRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final NotificationRepository notificationRepository;

    @Transactional(readOnly = true)
    public PatientProfileResponse getMyProfile(UserDetailsImpl currentUser) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));
        PatientProfile profile = patientProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile", "userId", user.getId()));
        return toResponse(user, profile);
    }

    @Transactional(readOnly = true)
    public PatientProfileResponse getPatientById(Long patientId, UserDetailsImpl viewer) {
        // Patients can only view their own profile; staff can view any
        boolean isSelf = viewer.getId().equals(patientId);
        boolean isStaff = viewer.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR") ||
                               a.getAuthority().equals("ROLE_NURSE")  ||
                               a.getAuthority().equals("ROLE_ADMIN"));
        if (!isSelf && !isStaff) {
            throw new AccessDeniedException("Access denied");
        }
        User user = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));
        PatientProfile profile = patientProfileRepository.findByUserId(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile", "userId", patientId));
        return toResponse(user, profile);
    }

    @Transactional
    public PatientProfileResponse updateProfile(UserDetailsImpl currentUser,
                                                UpdatePatientProfileRequest req) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));
        PatientProfile profile = patientProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile", "userId", user.getId()));

        if (req.getFullName()               != null) user.setFullName(req.getFullName());
        if (req.getPhone()                  != null) user.setPhone(req.getPhone());
        if (req.getDateOfBirth()            != null) profile.setDateOfBirth(req.getDateOfBirth());
        if (req.getGender()                 != null) profile.setGender(req.getGender());
        if (req.getBloodType()              != null) profile.setBloodType(req.getBloodType());
        if (req.getAddress()                != null) profile.setAddress(req.getAddress());
        if (req.getEmergencyContactName()   != null) profile.setEmergencyContactName(req.getEmergencyContactName());
        if (req.getEmergencyContactPhone()  != null) profile.setEmergencyContactPhone(req.getEmergencyContactPhone());
        if (req.getAllergies()              != null) profile.setAllergies(req.getAllergies());
        if (req.getCurrentMedications()    != null) profile.setCurrentMedications(req.getCurrentMedications());
        if (req.getMedicalHistory()        != null) profile.setMedicalHistory(req.getMedicalHistory());

        userRepository.save(user);
        patientProfileRepository.save(profile);
        return toResponse(user, profile);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getMyAppointments(UserDetailsImpl currentUser) {
        return appointmentRepository
                .findByPatientIdOrderByAppointmentDateTimeDesc(currentUser.getId())
                .stream().map(this::toAppointmentResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TriageResponse> getMyTriageHistory(UserDetailsImpl currentUser) {
        return triageAssessmentRepository
                .findByPatientIdOrderByCreatedAtDesc(currentUser.getId())
                .stream().map(this::toTriageResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getPatientDashboardStats(UserDetailsImpl currentUser) {
        long upcoming = appointmentRepository
                .findByPatientIdAndStatus(currentUser.getId(), Appointment.AppointmentStatus.SCHEDULED).size();
        long triageCount = triageAssessmentRepository
                .findByPatientIdOrderByCreatedAtDesc(currentUser.getId()).size();
        long unread = notificationRepository.countByUserIdAndIsReadFalse(currentUser.getId());

        return DashboardStatsResponse.builder()
                .upcomingAppointments(upcoming)
                .totalTriageSubmissions(triageCount)
                .unreadNotifications(unread)
                .build();
    }

    // ---- Mappers ----

    public PatientProfileResponse toResponse(User user, PatientProfile p) {
        return PatientProfileResponse.builder()
                .id(p.getId())
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .dateOfBirth(p.getDateOfBirth())
                .gender(p.getGender())
                .bloodType(p.getBloodType())
                .address(p.getAddress())
                .emergencyContactName(p.getEmergencyContactName())
                .emergencyContactPhone(p.getEmergencyContactPhone())
                .allergies(p.getAllergies())
                .currentMedications(p.getCurrentMedications())
                .medicalHistory(p.getMedicalHistory())
                .createdAt(p.getCreatedAt())
                .build();
    }

    public AppointmentResponse toAppointmentResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId())
                .patientId(a.getPatient().getId())
                .patientName(a.getPatient().getFullName())
                .doctorId(a.getDoctor() != null ? a.getDoctor().getId() : null)
                .doctorName(a.getDoctor() != null ? a.getDoctor().getFullName() : null)
                .appointmentDateTime(a.getAppointmentDateTime())
                .specialty(a.getSpecialty())
                .reason(a.getReason())
                .status(a.getStatus())
                .notes(a.getNotes())
                .createdAt(a.getCreatedAt())
                .build();
    }

    public TriageResponse toTriageResponse(TriageAssessment t) {
        List<String> riskFactors = t.getRiskFactors() != null
                ? List.of(t.getRiskFactors().split("\\|\\|"))
                : List.of();
        return TriageResponse.builder()
                .id(t.getId())
                .patientId(t.getPatient().getId())
                .patientName(t.getPatient().getFullName())
                .primarySymptom(t.getPrimarySymptom())
                .symptomDescription(t.getSymptomDescription())
                .symptomDuration(t.getSymptomDuration())
                .severityScore(t.getSeverityScore())
                .age(t.getAge())
                .temperature(t.getTemperature())
                .heartRate(t.getHeartRate())
                .bloodPressure(t.getBloodPressure())
                .oxygenSaturation(t.getOxygenSaturation())
                .respiratoryRate(t.getRespiratoryRate())
                .urgencyLevel(t.getUrgencyLevel())
                .riskScore(t.getRiskScore())
                .scoreType(t.getScoreType())
                .recommendedSpecialty(t.getRecommendedSpecialty())
                .riskFactors(riskFactors)
                .recommendedAction(t.getRecommendedAction())
                .requiresHumanReview(t.getRequiresHumanReview())
                .modelVersion(t.getModelVersion())
                .status(t.getStatus())
                .clinicianOverrideNote(t.getClinicianOverrideNote())
                .reviewedByName(t.getReviewedBy() != null ? t.getReviewedBy().getFullName() : null)
                .createdAt(t.getCreatedAt())
                .reviewedAt(t.getReviewedAt())
                .build();
    }
}
