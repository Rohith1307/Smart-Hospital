package com.medicore.dto.response;
import com.medicore.entity.Notification;
import java.time.LocalDateTime;
public class NotificationResponse {
    private Long id; private String title,message,resourceType; private Long resourceId; private Notification.NotificationType type; private Boolean isRead; private LocalDateTime createdAt;
    public NotificationResponse(){}
    public static Builder builder(){return new Builder();}
    public static class Builder{
        private final NotificationResponse r=new NotificationResponse();
        public Builder id(Long v){r.id=v;return this;} public Builder title(String v){r.title=v;return this;}
        public Builder message(String v){r.message=v;return this;} public Builder type(Notification.NotificationType v){r.type=v;return this;}
        public Builder resource(String type, Long id){r.resourceType=type;r.resourceId=id;return this;}
        public Builder isRead(Boolean v){r.isRead=v;return this;} public Builder createdAt(LocalDateTime v){r.createdAt=v;return this;}
        public NotificationResponse build(){return r;}
    }
    public Long getId(){return id;} public String getTitle(){return title;} public String getMessage(){return message;}
    public String getResourceType(){return resourceType;} public Long getResourceId(){return resourceId;}
    public Notification.NotificationType getType(){return type;} public Boolean getIsRead(){return isRead;} public LocalDateTime getCreatedAt(){return createdAt;}
}
