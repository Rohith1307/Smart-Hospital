package com.medicore.service;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CareGuideFallbackTest {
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
