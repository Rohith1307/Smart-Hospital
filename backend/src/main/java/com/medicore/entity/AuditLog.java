package com.medicore.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_user",    columnList = "user_id"),
    @Index(name = "idx_audit_action",  columnList = "action"),
    @Index(name = "idx_audit_created", columnList = "createdAt")
})
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 100) private String action;
    @Column(length = 100) private String resourceType;
    @Column private Long resourceId;
    @Column(columnDefinition = "TEXT") private String details;
    @Column(length = 50) private String ipAddress;

    @CreationTimestamp @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public AuditLog() {}
    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getResourceType() { return resourceType; }
    public void setResourceType(String v) { this.resourceType = v; }
    public Long getResourceId() { return resourceId; }
    public void setResourceId(Long v) { this.resourceId = v; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final AuditLog a = new AuditLog();
        public Builder user(User v) { a.user = v; return this; }
        public Builder action(String v) { a.action = v; return this; }
        public Builder resourceType(String v) { a.resourceType = v; return this; }
        public Builder resourceId(Long v) { a.resourceId = v; return this; }
        public Builder details(String v) { a.details = v; return this; }
        public AuditLog build() { return a; }
    }
}
