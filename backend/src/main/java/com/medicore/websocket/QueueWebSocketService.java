package com.medicore.websocket;

import com.medicore.dto.response.QueueResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class QueueWebSocketService {
    private static final Logger log = LoggerFactory.getLogger(QueueWebSocketService.class);
    private final SimpMessagingTemplate messagingTemplate;

    public QueueWebSocketService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastQueueUpdate(List<QueueResponse> queue) {
        Runnable send = () -> {
            try {
                messagingTemplate.convertAndSend("/topic/queue", queue);
            } catch (Exception e) {
                log.warn("WebSocket broadcast failed: {}", e.getMessage());
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { send.run(); }
            });
        } else {
            send.run();
        }
    }

    public void sendUserNotification(String email) {
        Runnable send = () -> {
            try {
                messagingTemplate.convertAndSendToUser(email, "/queue/notifications", "refresh");
            } catch (Exception e) {
                log.warn("User notification push failed: {}", e.getMessage());
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { send.run(); }
            });
        } else {
            send.run();
        }
    }
}
