package com.medicore.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class RegisterRequestValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsEmailFromAnyDomainAndPasswordWithAllowedCharacters() {
        RegisterRequest request = validRequest();
        request.setEmail("patient.name+care@example.org");
        request.setPassword("Care@123");
        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void rejectsMalformedEmailAndPasswordsWithoutRequiredShape() {
        RegisterRequest request = validRequest();
        request.setEmail("patient-at-example.org");
        assertThat(validator.validate(request)).extracting(v -> v.getPropertyPath().toString()).contains("email");
        request.setEmail("patient@example.org");
        for (String password : new String[]{"1Care@12", "Care1234", "Care@1", "Care!123"}) {
            request.setPassword(password);
            assertThat(validator.validate(request)).extracting(v -> v.getPropertyPath().toString())
                    .as("password: %s", password).contains("password");
        }
    }

    private RegisterRequest validRequest() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Demo Patient");
        request.setEmail("patient@example.org");
        request.setPassword("Care@123");
        request.setDateOfBirth(LocalDate.of(2000, 1, 1));
        return request;
    }
}
