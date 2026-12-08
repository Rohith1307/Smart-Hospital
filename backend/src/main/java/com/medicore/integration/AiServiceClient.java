package com.medicore.integration;

import com.medicore.dto.request.TriageRequest;
import com.medicore.entity.TriageAssessment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class AiServiceClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${app.ai-service.base-url}")
    private String aiServiceBaseUrl;

    @Value("${app.ai-service.timeout-seconds}")
    private int timeoutSeconds;

    /**
     * Call the Python FastAPI triage endpoint and populate the assessment entity.
     * Throws an exception if the service is unavailable — caller handles fallback.
     */
    public void assessTriage(TriageAssessment assessment, TriageRequest req) {
        WebClient client = webClientBuilder
                .baseUrl(aiServiceBaseUrl)
                .build();

        Map<String, Object> payload = Map.of(
                "age",                   req.getAge() != null ? req.getAge() : 0,
                "primarySymptom",        req.getPrimarySymptom(),
                "symptomDescription",    req.getSymptomDescription() != null ? req.getSymptomDescription() : "",
                "symptomDuration",       req.getSymptomDuration() != null ? req.getSymptomDuration() : "",
                "severityScore",         req.getSeverityScore(),
                "temperature",           req.getTemperature(),
                "heartRate",             req.getHeartRate(),
                "bloodPressure",         req.getBloodPressure() != null ? req.getBloodPressure() : "",
                "oxygenSaturation",      req.getOxygenSaturation(),
                "respiratoryRate",       req.getRespiratoryRate(),
                "relevantHistory",       req.getRelevantHistory() != null ? req.getRelevantHistory() : "",
                "allergies",             req.getAllergies() != null ? req.getAllergies() : "",
                "currentMedications",    req.getCurrentMedications() != null ? req.getCurrentMedications() : ""
        );

        @SuppressWarnings("unchecked")
        Map<String, Object> response = client.post()
                .uri("/api/triage/assess")
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .block();

        if (response != null) {
            String level = (String) response.get("urgencyLevel");
            if (level != null) {
                assessment.setUrgencyLevel(TriageAssessment.UrgencyLevel.valueOf(level));
            }
            assessment.setRiskScore(response.get("riskScore") instanceof Number n ? n.intValue() : null);
            assessment.setScoreType((String) response.get("scoreType"));
            assessment.setRecommendedSpecialty((String) response.get("recommendedSpecialty"));
            assessment.setRecommendedAction((String) response.get("recommendedAction"));
            assessment.setRequiresHumanReview(
                    response.get("requiresHumanReview") instanceof Boolean b ? b : true);
            assessment.setModelVersion((String) response.get("modelVersion"));

            // Join risk factors list into pipe-delimited string
            @SuppressWarnings("unchecked")
            List<String> factors = (List<String>) response.get("riskFactors");
            if (factors != null) {
                assessment.setRiskFactors(String.join("||", factors));
            }
            log.info("AI triage complete: urgency={}, score={}",
                     assessment.getUrgencyLevel(), assessment.getRiskScore());
        }
    }

    public boolean isHealthy() {
        try {
            WebClient client = webClientBuilder.baseUrl(aiServiceBaseUrl).build();
            Map<?, ?> resp = client.get()
                    .uri("/api/triage/health")
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(Duration.ofSeconds(3))
                    .block();
            return resp != null && "UP".equals(resp.get("status"));
        } catch (Exception e) {
            log.debug("AI service health check failed: {}", e.getMessage());
            return false;
        }
    }
}
