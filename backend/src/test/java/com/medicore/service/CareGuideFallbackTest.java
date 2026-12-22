package com.medicore.service;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CareGuideFallbackTest {
    @Test
    void everySuggestedQuestionHasAWorkingOfflineDestination() {
        String[][] suggestions = {
            {"patient", "How do I book an appointment?", "/patient/appointments"},
            {"patient", "Where are my records?", "/patient/records"},
            {"patient", "How do I share symptoms?", "/patient/assessment"},
            {"patient", "How do I update my profile?", "/patient/settings"},
            {"doctor", "Where is the patient queue?", "/doctor/queue"},
            {"doctor", "How do I find patient records?", "/doctor/patients"},
            {"doctor", "Where are my appointments?", "/doctor/appointments"},
            {"doctor", "How do I change my profile?", "/doctor/settings"},
            {"nurse", "Where is patient intake?", "/nurse/intake"},
            {"nurse", "How do I view assigned patients?", "/nurse/assignments"},
            {"nurse", "Where are my appointments?", "/nurse/appointments"},
            {"nurse", "How do I change my profile?", "/nurse/settings"}
        };
        for (String[] suggestion : suggestions) {
            assertThat(CareGuideFallback.answer(suggestion[1], suggestion[0]).getActionPath())
                .as(suggestion[0] + ": " + suggestion[1]).isEqualTo(suggestion[2]);
        }
    }

    @Test
    void nurseCanStillFindPatientIntakeDuringAiOutage() {
        var reply = CareGuideFallback.answer("Where is patient intake?", "nurse");
        assertThat(reply.getActionPath()).isEqualTo("/nurse/intake");
        assertThat(reply.getSource()).isEqualTo("local");
    }

    @Test
    void generalQuestionDoesNotPretendToBeAnAiReply() {
        var reply = CareGuideFallback.answer("Hi", "doctor");
        assertThat(reply.getReply()).contains("online AI is temporarily unavailable");
        assertThat(reply.isShowOptions()).isTrue();
    }
}
