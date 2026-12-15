package com.medicore.websocket;

import com.medicore.dto.response.QueueResponse;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.support.ExecutorSubscribableChannel;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronizationUtils;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class QueueWebSocketServiceTest {
    @Test
    void queueUpdateIsSentOnlyAfterCommit() {
        List<Message<?>> messages = new ArrayList<>();
        ExecutorSubscribableChannel channel = new ExecutorSubscribableChannel();
        channel.subscribe(messages::add);
        QueueWebSocketService service = new QueueWebSocketService(new SimpMessagingTemplate(channel));

        TransactionSynchronizationManager.initSynchronization();
        try {
            service.broadcastQueueUpdate(List.of(new QueueResponse()));
            assertThat(messages).isEmpty();

            TransactionSynchronizationUtils.triggerAfterCommit();
            assertThat(messages).hasSize(1);
            assertThat(messages.get(0).getHeaders().get(SimpMessageHeaderAccessor.DESTINATION_HEADER))
                    .isEqualTo("/topic/queue");
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void notificationSignalIsSentToRecipientAfterCommit() {
        List<Message<?>> messages = new ArrayList<>();
        ExecutorSubscribableChannel channel = new ExecutorSubscribableChannel();
        channel.subscribe(messages::add);
        QueueWebSocketService service = new QueueWebSocketService(new SimpMessagingTemplate(channel));

        TransactionSynchronizationManager.initSynchronization();
        try {
            service.sendUserNotification("patient@example.com");
            assertThat(messages).isEmpty();

            TransactionSynchronizationUtils.triggerAfterCommit();
            assertThat(messages).hasSize(1);
            assertThat(messages.get(0).getHeaders().get(SimpMessageHeaderAccessor.DESTINATION_HEADER))
                    .isEqualTo("/user/patient@example.com/queue/notifications");
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }
}
