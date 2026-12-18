package com.medicore.integration;

import com.medicore.dto.request.TriageRequest;
import com.medicore.dto.request.IntakeGuideRequest;
import com.medicore.dto.request.CareGuideRequest;
import com.medicore.entity.User;
import com.medicore.repository.TriageAssessmentRepository;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import com.medicore.service.TriageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@EnabledIfEnvironmentVariable(named = "MEDICORE_INTEGRATION", matches = "true")
class AssessmentIntegrationSmokeTest {
    @Autowired private UserRepository users;
    @Autowired private TriageAssessmentRepository assessments;
    @Autowired private TriageService triage;
    @Autowired private AiServiceClient ai;

    @Test
    void assessmentUsesPythonServiceAndPersistsClinicalReviewData() {
        User patient = User.builder()
                .fullName("Integration Patient")
                .email("integration-patient-rollback@example.com")
                .password("not-used")
                .build();
        users.save(patient);

        TriageRequest request = new TriageRequest();
        request.setAge(35);
        request.setPrimarySymptom("Headache");
        request.setSeverityScore(5);

        var result = triage.submitAssessment(request,
                new UserDetailsImpl(patient.getId(), patient.getFullName(), patient.getEmail(), "", List.of()));

        assertThat(result.getScoreType()).isEqualTo("RULE_BASED_REVIEW_REQUIRED");
        assertThat(result.getRequiresHumanReview()).isTrue();
        assertThat(assessments.findByPatientIdOrderByCreatedAtDesc(patient.getId())).hasSize(1);
    }

    @Test
    void intakeGuideUsesPythonServiceWithoutReturningAnAssessment() {
        IntakeGuideRequest request = new IntakeGuideRequest();
        request.setPrimarySymptom("Headache");

        var guide = ai.getIntakeGuide(request);

        assertThat(guide.getFollowUpQuestion()).contains("changed");
    }

    @Test
    void careGuideRepliesToAppQuestionThroughPythonService() {
        var reply = ai.chat("How do I book an appointment?", "patient");
        assertThat(reply.getActionPath()).isEqualTo("/patient/appointments");
        var followUp = ai.chat("Can you explain that?", "patient", false,
                List.of(new CareGuideRequest.CareGuideTurn("user", "Where are appointments?")));
        assertThat(followUp.getReply()).isNotBlank();
    }
}
