package com.medicore.integration;

import com.medicore.dto.request.TriageRequest;
import com.medicore.dto.request.IntakeGuideRequest;
import com.medicore.dto.request.CareGuideRequest;
import com.medicore.dto.response.IntakeGuideResponse;
import com.medicore.dto.response.CareGuideResponse;
import com.medicore.entity.TriageAssessment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Component
public class AiServiceClient {
    private static final Logger log = LoggerFactory.getLogger(AiServiceClient.class);
    private final WebClient.Builder webClientBuilder;

    @Value("${app.ai-service.base-url}") private String aiServiceBaseUrl;
    @Value("${app.ai-service.timeout-seconds}") private int timeoutSeconds;

    public AiServiceClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public void assessTriage(TriageAssessment assessment, TriageRequest req) {
        WebClient client = webClientBuilder.baseUrl(aiServiceBaseUrl).build();
        Map<String, Object> payload = buildPayload(req);

        @SuppressWarnings("unchecked")
        Map<String, Object> response = client.post().uri("/api/triage/assess")
                .bodyValue(payload).retrieve().bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(timeoutSeconds)).block();

        if (response == null || !(response.get("urgencyLevel") instanceof String level)
                || !(response.get("riskScore") instanceof Number score)
                || !(response.get("recommendedSpecialty") instanceof String)
                || !(response.get("recommendedAction") instanceof String)) {
            throw new IllegalStateException("AI service returned an incomplete assessment");
        }
        assessment.setUrgencyLevel(TriageAssessment.UrgencyLevel.valueOf(level));
        assessment.setRiskScore(score.intValue());
        assessment.setScoreType((String) response.get("scoreType"));
        assessment.setRecommendedSpecialty((String) response.get("recommendedSpecialty"));
        assessment.setRecommendedAction((String) response.get("recommendedAction"));
        assessment.setRequiresHumanReview(true);
        assessment.setModelVersion((String) response.get("modelVersion"));
        @SuppressWarnings("unchecked")
        List<String> factors = (List<String>) response.get("riskFactors");
        if (factors != null) assessment.setRiskFactors(String.join("||", factors));
        log.info("AI triage complete: urgency={}", assessment.getUrgencyLevel());
    }

    public IntakeGuideResponse getIntakeGuide(IntakeGuideRequest request) {
        IntakeGuideResponse response = webClientBuilder.baseUrl(aiServiceBaseUrl).build()
                .post().uri("/api/triage/guide")
                .bodyValue(Map.of("primarySymptom", request.getPrimarySymptom()))
                .retrieve().bodyToMono(IntakeGuideResponse.class)
                .timeout(Duration.ofSeconds(timeoutSeconds)).block();
        if (response == null || response.getFollowUpQuestion() == null
                || response.getFollowUpQuestion().isBlank()) {
            throw new IllegalStateException("AI service returned an incomplete intake question");
        }
        return response;
    }

    public CareGuideResponse chat(String message, String role) { return chat(message, role, false, List.of()); }

    public CareGuideResponse chat(String message, String role, boolean allowOnline) {
        return chat(message, role, allowOnline, List.of());
    }

    public CareGuideResponse chat(String message, String role, boolean allowOnline,
                                  List<CareGuideRequest.CareGuideTurn> history) {
        CareGuideResponse response = webClientBuilder.baseUrl(aiServiceBaseUrl).build()
                .post().uri("/api/triage/chat")
                .bodyValue(Map.of("message", message, "role", role, "allowOnline", allowOnline,
                        "history", history == null ? List.of() : history))
                .retrieve().bodyToMono(CareGuideResponse.class)
                .timeout(Duration.ofSeconds(timeoutSeconds)).block();
        if (response == null || response.getReply() == null || response.getReply().isBlank()) {
            throw new IllegalStateException("AI service returned an incomplete care guide reply");
        }
        return response;
    }

    public boolean isOnlineChatAvailable() {
        @SuppressWarnings("unchecked")
        Map<String, Object> response = webClientBuilder.baseUrl(aiServiceBaseUrl).build()
                .get().uri("/api/triage/chat-capabilities")
                .retrieve().bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(timeoutSeconds)).block();
        return response != null && Boolean.TRUE.equals(response.get("onlineAvailable"));
    }

    static Map<String, Object> buildPayload(TriageRequest req) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("age", req.getAge());
        payload.put("primarySymptom", req.getPrimarySymptom());
        payload.put("severityScore", req.getSeverityScore());
        payload.put("symptomDescription", req.getSymptomDescription() != null ? req.getSymptomDescription() : "");
        payload.put("symptomDuration", req.getSymptomDuration() != null ? req.getSymptomDuration() : "");
        payload.put("relevantHistory", req.getRelevantHistory() != null ? req.getRelevantHistory() : "");
        payload.put("allergies", req.getAllergies() != null ? req.getAllergies() : "");
        payload.put("currentMedications", req.getCurrentMedications() != null ? req.getCurrentMedications() : "");
        if (req.getTemperature() != null) payload.put("temperature", req.getTemperature());
        if (req.getHeartRate() != null) payload.put("heartRate", req.getHeartRate());
        if (req.getBloodPressure() != null && !req.getBloodPressure().isBlank()) payload.put("bloodPressure", req.getBloodPressure());
        if (req.getOxygenSaturation() != null) payload.put("oxygenSaturation", req.getOxygenSaturation());
        if (req.getRespiratoryRate() != null) payload.put("respiratoryRate", req.getRespiratoryRate());
        return payload;
    }

    public boolean isHealthy() {
        try {
            WebClient client = webClientBuilder.baseUrl(aiServiceBaseUrl).build();
            @SuppressWarnings("unchecked")
            Map<String, Object> resp = client.get().uri("/api/triage/health")
                    .retrieve().bodyToMono(Map.class).timeout(Duration.ofSeconds(3)).block();
            return resp != null && "UP".equals(resp.get("status"));
        } catch (Exception e) {
            return false;
        }
    }
}
