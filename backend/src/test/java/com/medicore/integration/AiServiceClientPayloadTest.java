package com.medicore.integration;

import com.medicore.dto.request.TriageRequest;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AiServiceClientPayloadTest {
    @Test
    void omittedOptionalVitalsAreNotSentAsZero() {
        TriageRequest request = new TriageRequest();
        request.setAge(35);
        request.setPrimarySymptom("Headache");
        request.setSeverityScore(5);

        var payload = AiServiceClient.buildPayload(request);

        assertThat(payload).containsEntry("age", 35).containsEntry("severityScore", 5)
                .doesNotContainKeys("temperature", "heartRate", "bloodPressure",
                        "oxygenSaturation", "respiratoryRate");
    }

    @Test
    void suppliedVitalsArePreserved() {
        TriageRequest request = new TriageRequest();
        request.setAge(35);
        request.setPrimarySymptom("Cough");
        request.setSeverityScore(5);
        request.setOxygenSaturation(96);
        request.setHeartRate(82);

        assertThat(AiServiceClient.buildPayload(request))
                .containsEntry("oxygenSaturation", 96).containsEntry("heartRate", 82);
    }

    @Test
    void ageIsRequiredBeforeCallingTheAiService() {
        TriageRequest request = new TriageRequest();
        request.setPrimarySymptom("Headache");
        request.setSeverityScore(5);

        var validator = Validation.buildDefaultValidatorFactory().getValidator();
        assertThat(validator.validate(request)).extracting(v -> v.getPropertyPath().toString())
                .contains("age");
    }

    @Test
    void blankBloodPressureIsOptionalButImplausibleValuesAreRejected() {
        TriageRequest request = new TriageRequest();
        request.setAge(35);
        request.setPrimarySymptom("Headache");
        request.setSeverityScore(5);
        var validator = Validation.buildDefaultValidatorFactory().getValidator();

        request.setBloodPressure("");
        assertThat(validator.validate(request)).isEmpty();

        request.setBloodPressure("500/80");
        assertThat(validator.validate(request)).extracting(v -> v.getPropertyPath().toString())
                .contains("bloodPressurePlausible");
    }
}
