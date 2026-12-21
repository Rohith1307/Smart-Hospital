package com.medicore.service;

import com.medicore.dto.request.TriageRequest;
import com.medicore.dto.response.QueueResponse;
import com.medicore.dto.response.TriageResponse;
import com.medicore.entity.*;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.integration.AiServiceClient;
import com.medicore.repository.*;
import com.medicore.security.UserDetailsImpl;
import com.medicore.websocket.QueueWebSocketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TriageService {
    private static final Logger log = LoggerFactory.getLogger(TriageService.class);
    private final TriageAssessmentRepository triageRepository;
    private final PatientQueueRepository queueRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final AuditLogRepository auditLogRepository;
    private final AiServiceClient aiServiceClient;
    private final QueueWebSocketService wsService;
    private final DoctorService doctorService;
    private final PatientService patientService;

    public TriageService(TriageAssessmentRepository tr, PatientQueueRepository qr, UserRepository ur,
                         NotificationRepository nr, AuditLogRepository al, AiServiceClient ai,
                         QueueWebSocketService ws, DoctorService ds, PatientService ps) {
        this.triageRepository=tr; this.queueRepository=qr; this.userRepository=ur;
        this.notificationRepository=nr; this.auditLogRepository=al; this.aiServiceClient=ai;
        this.wsService=ws; this.doctorService=ds; this.patientService=ps;
    }

    @Transactional
    public TriageResponse submitAssessment(TriageRequest req, UserDetailsImpl currentUser) {
        User patient = userRepository.getReferenceById(currentUser.getId());

        TriageAssessment assessment = TriageAssessment.builder()
                .patient(patient).primarySymptom(req.getPrimarySymptom())
                .symptomDescription(req.getSymptomDescription()).symptomDuration(req.getSymptomDuration())
                .severityScore(req.getSeverityScore()).temperature(req.getTemperature())
                .heartRate(req.getHeartRate()).bloodPressure(req.getBloodPressure())
                .oxygenSaturation(req.getOxygenSaturation()).respiratoryRate(req.getRespiratoryRate())
                .age(req.getAge()).relevantHistory(req.getRelevantHistory())
                .allergies(req.getAllergies()).currentMedications(req.getCurrentMedications()).build();

        try {
            aiServiceClient.assessTriage(assessment, req);
        } catch (Exception e) {
            log.warn("AI service unavailable, using fallback rules: {}", e.getMessage());
            applyFallbackRules(assessment);
        }

        triageRepository.save(assessment);

        int nextPosition = queueRepository.findMaxActivePosition().orElse(0) + 1;
        PatientQueue queueEntry = PatientQueue.builder()
                .triageAssessment(assessment).patient(patient)
                .urgencyLevel(assessment.getUrgencyLevel()).position(nextPosition).build();
        queueRepository.save(queueEntry);

        notificationRepository.save(Notification.builder().user(patient)
                .title("Triage Assessment Complete")
                .message("Your triage has been assessed. Urgency: " + assessment.getUrgencyLevel() + ". A clinician will review shortly.")
                .resource("triage", assessment.getId())
                .type(Notification.NotificationType.TRIAGE_RESULT).build());
        wsService.sendUserNotification(patient.getEmail());

        for (User nurse : userRepository.findActiveUsersByRoleName(Role.RoleName.ROLE_NURSE)) {
            notificationRepository.save(Notification.builder().user(nurse)
                    .title("New Symptom Assessment")
                    .message(patient.getFullName() + " submitted a symptom assessment. Review their care flow in Patient intake.")
                    .resource("queue", queueEntry.getId())
                    .type(Notification.NotificationType.QUEUE_UPDATE).build());
            wsService.sendUserNotification(nurse.getEmail());
        }

        auditLogRepository.save(AuditLog.builder().user(patient).action("TRIAGE_SUBMITTED")
                .resourceType("TriageAssessment").resourceId(assessment.getId())
                .details("Primary symptom: " + req.getPrimarySymptom()).build());

        wsService.broadcastQueueUpdate(getActiveQueue());
        return patientService.toTriageResponse(assessment);
    }

    @Transactional(readOnly=true)
    public List<TriageResponse> getPatientTriageHistory(Long patientId, UserDetailsImpl viewer) {
        patientService.requirePatientAccess(patientId, viewer);
        return triageRepository.findByPatientIdOrderByCreatedAtDesc(patientId)
                .stream().map(patientService::toTriageResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly=true)
    public List<QueueResponse> getActiveQueue() {
        List<PatientQueue.QueueStatus> active = Arrays.asList(
                PatientQueue.QueueStatus.WAITING, PatientQueue.QueueStatus.CALLED, PatientQueue.QueueStatus.IN_PROGRESS);
        return queueRepository.findByStatusInOrderByPositionAsc(active)
                .stream().map(doctorService::toQueueResponse).collect(Collectors.toList());
    }

    private void applyFallbackRules(TriageAssessment a) {
        int score = a.getSeverityScore() * 8;
        if (a.getOxygenSaturation() != null && a.getOxygenSaturation() < 90)  score += 25;
        if (a.getHeartRate() != null && (a.getHeartRate() < 40 || a.getHeartRate() > 140)) score += 20;
        if (a.getTemperature() != null && a.getTemperature() > 39.0) score += 10;
        if (a.getTemperature() != null && a.getTemperature() < 35.5) score += 15;
        score = Math.min(score, 100);

        TriageAssessment.UrgencyLevel level;
        String action;
        if      (score >= 75) { level = TriageAssessment.UrgencyLevel.CRITICAL; action = "Immediate clinical evaluation required"; }
        else if (score >= 55) { level = TriageAssessment.UrgencyLevel.HIGH;     action = "Prompt clinical evaluation recommended"; }
        else if (score >= 35) { level = TriageAssessment.UrgencyLevel.MODERATE; action = "Clinical evaluation within reasonable timeframe"; }
        else                  { level = TriageAssessment.UrgencyLevel.LOW;      action = "Routine clinical evaluation"; }

        a.setUrgencyLevel(level);
        a.setRiskScore(score);
        a.setScoreType("RULE_BASED_REVIEW_REQUIRED");
        a.setRecommendedSpecialty(mapSymptomToSpecialty(a.getPrimarySymptom()));
        a.setRecommendedAction(action);
        a.setRequiresHumanReview(true);
        a.setModelVersion("fallback-1.0");

        StringBuilder factors = new StringBuilder();
        if (a.getSeverityScore() >= 7) factors.append("High patient-reported severity||");
        if (a.getOxygenSaturation() != null && a.getOxygenSaturation() < 90) factors.append("Low oxygen saturation||");
        if (a.getHeartRate() != null && (a.getHeartRate() < 40 || a.getHeartRate() > 140)) factors.append("Heart rate outside normal range||");
        if (a.getTemperature() != null && a.getTemperature() > 39.0) factors.append("Elevated temperature||");
        String rf = factors.toString();
        a.setRiskFactors(rf.isEmpty() ? "Moderate clinical indicators" : rf.replaceAll("\\|\\|$",""));
    }

    private String mapSymptomToSpecialty(String symptom) {
        if (symptom == null) return "General Medicine";
        String s = symptom.toLowerCase();
        if (s.contains("chest")||s.contains("heart")||s.contains("palpitat")) return "Cardiology";
        if (s.contains("headache")||s.contains("seizure")||s.contains("dizz")||s.contains("neuro")) return "Neurology";
        if (s.contains("skin")||s.contains("rash")||s.contains("itch")) return "Dermatology";
        if (s.contains("bone")||s.contains("joint")||s.contains("fracture")||s.contains("back")) return "Orthopedics";
        if (s.contains("breath")||s.contains("cough")||s.contains("asthma")||s.contains("lung")) return "Pulmonology";
        if (s.contains("stomach")||s.contains("abdomen")||s.contains("nausea")||s.contains("bowel")) return "Gastroenterology";
        if (s.contains("child")||s.contains("infant")||s.contains("pediatric")) return "Pediatrics";
        return "General Medicine";
    }
}
