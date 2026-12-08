package com.medicore.service;

import com.medicore.dto.response.NotificationResponse;
import com.medicore.entity.Notification;
import com.medicore.exception.ResourceNotFoundException;
import com.medicore.repository.NotificationRepository;
import com.medicore.security.UserDetailsImpl;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository n) { this.notificationRepository = n; }

    @Transactional(readOnly=true)
    public List<NotificationResponse> getMyNotifications(UserDetailsImpl cu) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(cu.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public NotificationResponse markAsRead(Long id, UserDetailsImpl cu) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification","id",id));
        if (!n.getUser().getId().equals(cu.getId())) throw new AccessDeniedException("Cannot access this notification");
        n.setIsRead(true);
        notificationRepository.save(n);
        return toResponse(n);
    }

    @Transactional
    public void markAllRead(UserDetailsImpl cu) {
        List<Notification> unread = notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(cu.getId());
        unread.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(unread);
    }

    public NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder().id(n.getId()).title(n.getTitle())
                .message(n.getMessage()).type(n.getType()).isRead(n.getIsRead())
                .createdAt(n.getCreatedAt()).build();
    }
}
