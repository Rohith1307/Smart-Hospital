package com.medicore.service;

import com.medicore.dto.response.NotificationResponse;
import com.medicore.entity.Notification;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.repository.NotificationRepository;
import com.medicore.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(UserDetailsImpl currentUser) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public NotificationResponse markAsRead(Long notifId, UserDetailsImpl currentUser) {
        Notification n = notificationRepository.findById(notifId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notifId));
        if (!n.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Cannot access this notification");
        }
        n.setIsRead(true);
        notificationRepository.save(n);
        return toResponse(n);
    }

    @Transactional
    public void markAllRead(UserDetailsImpl currentUser) {
        List<Notification> unread = notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(currentUser.getId());
        unread.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(unread);
    }

    public NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .title(n.getTitle())
                .message(n.getMessage())
                .type(n.getType())
                .isRead(n.getIsRead())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
