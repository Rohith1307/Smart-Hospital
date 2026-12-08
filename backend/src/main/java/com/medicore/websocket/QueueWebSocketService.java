package com.medicore.websocket;

import com.medicore.dto.response.QueueResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class QueueWebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    /** Broadcast the full active queue to all connected authorized clients. */
    public void broadcastQueueUpdate(List<QueueResponse> queue) {
        try {
            messagingTemplate.convertAndSend("/topic/queue", queue);
            log.debug("Queue update broadcast: {} entries", queue.size());
        } catch (Exception e) {
            log.warn("WebSocket broadcast failed: {}", e.getMessage());
        }
    }

    /** Push a notification to a specific user's personal channel. */
    public void sendUserNotification(Long userId, Object payload) {
        try {
            messagingTemplate.convertAndSendToUser(
                    userId.toString(), "/queue/notifications", payload);
        } catch (Exception e) {
            log.warn("User notification push failed for userId {}: {}", userId, e.getMessage());
        }
    }
}
