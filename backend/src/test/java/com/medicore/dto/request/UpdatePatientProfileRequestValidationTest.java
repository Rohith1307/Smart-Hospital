package com.medicore.dto.request;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class UpdatePatientProfileRequestValidationTest {
    @Test
    void rejectsBlankNameInvalidPhoneAndFutureBirthDate() {
        UpdatePatientProfileRequest request = new UpdatePatientProfileRequest();
        request.setFullName("  ");
        request.setPhone("not-a-number");
        request.setDateOfBirth(LocalDate.now().plusDays(1));

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(request))
                    .extracting(v -> v.getPropertyPath().toString())
                    .contains("fullName", "phone", "dateOfBirth");
        }
    }

    @Test
    void optionalPhoneCanBeCleared() {
        UpdatePatientProfileRequest request = new UpdatePatientProfileRequest();
        request.setPhone("");

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(request)).isEmpty();
        }
    }
}
