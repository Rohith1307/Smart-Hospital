package com.medicore.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications", indexes = {
    @Index(name = "idx_notif_user", columnList = "user_id"),
    @Index(name = "idx_notif_read", columnList = "isRead")
})
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 200) private String title;
    @Column(columnDefinition = "TEXT") private String message;
    @Column(length = 40) private String resourceType;
    private Long resourceId;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private NotificationType type;

    @Column(nullable = false) private Boolean isRead = false;

    @CreationTimestamp @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum NotificationType { TRIAGE_RESULT, APPOINTMENT_REMINDER, APPOINTMENT_UPDATE, VITALS_ALERT, SYSTEM, QUEUE_UPDATE }

    public Notification() {}
    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getResourceType() { return resourceType; }
    public Long getResourceId() { return resourceId; }
    public NotificationType getType() { return type; }
    public void setType(NotificationType type) { this.type = type; }
    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final Notification n = new Notification();
        public Builder user(User v) { n.user = v; return this; }
        public Builder title(String v) { n.title = v; return this; }
        public Builder message(String v) { n.message = v; return this; }
        public Builder resource(String type, Long id) { n.resourceType = type; n.resourceId = id; return this; }
        public Builder type(NotificationType v) { n.type = v; return this; }
        public Notification build() { return n; }
    }
}
