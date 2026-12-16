package com.medicore.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "MEDICORE_INTEGRATION", matches = "true")
class SecurityHttpStatusIntegrationTest {
    @Autowired private MockMvc mvc;

    @Test
    void anonymousApiRequestReturnsUnauthorized() throws Exception {
        mvc.perform(get("/api/patients/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void signedInUserWithoutPatientRoleRemainsForbidden() throws Exception {
        mvc.perform(get("/api/patients/me")).andExpect(status().isForbidden());
    }
}
