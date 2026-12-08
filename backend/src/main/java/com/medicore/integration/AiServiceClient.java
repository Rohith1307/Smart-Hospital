package com.medicore.integration;

import com.medicore.dto.request.TriageRequest;
import com.medicore.entity.TriageAssessment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;
import java.util.List;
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
        Map<String, Object> payload = Map.ofEntries(
                Map.entry("age",                req.getAge() != null ? req.getAge() : 0),
                Map.entry("primarySymptom",     req.getPrimarySymptom()),
                Map.entry("symptomDescription", req.getSymptomDescription() != null ? req.getSymptomDescription() : ""),
                Map.entry("symptomDuration",    req.getSymptomDuration() != null ? req.getSymptomDuration() : ""),
                Map.entry("severityScore",      req.getSeverityScore()),
                Map.entry("temperature",        req.getTemperature() != null ? req.getTemperature() : 0),
                Map.entry("heartRate",          req.getHeartRate() != null ? req.getHeartRate() : 0),
                Map.entry("bloodPressure",      req.getBloodPressure() != null ? req.getBloodPressure() : ""),
                Map.entry("oxygenSaturation",   req.getOxygenSaturation() != null ? req.getOxygenSaturation() : 0),
                Map.entry("respiratoryRate",    req.getRespiratoryRate() != null ? req.getRespiratoryRate() : 0),
                Map.entry("relevantHistory",    req.getRelevantHistory() != null ? req.getRelevantHistory() : ""),
                Map.entry("allergies",          req.getAllergies() != null ? req.getAllergies() : ""),
                Map.entry("currentMedications", req.getCurrentMedications() != null ? req.getCurrentMedications() : "")
        );

        @SuppressWarnings("unchecked")
        Map<String, Object> response = client.post().uri("/api/triage/assess")
                .bodyValue(payload).retrieve().bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(timeoutSeconds)).block();

        if (response != null) {
            String level = (String) response.get("urgencyLevel");
            if (level != null) assessment.setUrgencyLevel(TriageAssessment.UrgencyLevel.valueOf(level));
            assessment.setRiskScore(response.get("riskScore") instanceof Number n ? n.intValue() : null);
            assessment.setScoreType((String) response.get("scoreType"));
            assessment.setRecommendedSpecialty((String) response.get("recommendedSpecialty"));
            assessment.setRecommendedAction((String) response.get("recommendedAction"));
            assessment.setRequiresHumanReview(response.get("requiresHumanReview") instanceof Boolean b ? b : true);
            assessment.setModelVersion((String) response.get("modelVersion"));
            @SuppressWarnings("unchecked")
            List<String> factors = (List<String>) response.get("riskFactors");
            if (factors != null) assessment.setRiskFactors(String.join("||", factors));
            log.info("AI triage complete: urgency={}", assessment.getUrgencyLevel());
        }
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
