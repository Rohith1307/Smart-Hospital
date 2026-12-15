package com.medicore.dto.request;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class VitalSignsRequestValidationTest {
    @Test
    void optionalBloodPressureCanBeLeftBlank() {
        VitalSignsRequest request = new VitalSignsRequest();
        request.setPatientId(18L);
        request.setBloodPressure("");

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(request)).isEmpty();
        }
    }
}
