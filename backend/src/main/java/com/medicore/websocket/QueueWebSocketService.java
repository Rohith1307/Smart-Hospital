package com.medicore.websocket;

import com.medicore.dto.response.QueueResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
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
        try {
            messagingTemplate.convertAndSend("/topic/queue", queue);
        } catch (Exception e) {
            log.warn("WebSocket broadcast failed: {}", e.getMessage());
        }
    }

    public void sendUserNotification(Long userId, Object payload) {
        try {
            messagingTemplate.convertAndSendToUser(userId.toString(), "/queue/notifications", payload);
        } catch (Exception e) {
            log.warn("User notification push failed for userId {}: {}", userId, e.getMessage());
        }
    }
}
