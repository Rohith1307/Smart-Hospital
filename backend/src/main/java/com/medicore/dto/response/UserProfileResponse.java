package com.medicore.dto.response;
import java.time.LocalDateTime;
import java.util.List;
public class UserProfileResponse {
    private Long id; private String fullName,email,phone,avatarDataUrl; private List<String> roles; private Boolean enabled; private LocalDateTime createdAt;
    public UserProfileResponse(){}
    public static Builder builder(){return new Builder();}
    public static class Builder{
        private final UserProfileResponse r=new UserProfileResponse();
        public Builder id(Long v){r.id=v;return this;} public Builder fullName(String v){r.fullName=v;return this;}
        public Builder email(String v){r.email=v;return this;} public Builder phone(String v){r.phone=v;return this;}
        public Builder avatarDataUrl(String v){r.avatarDataUrl=v;return this;}
        public Builder roles(List<String> v){r.roles=v;return this;} public Builder enabled(Boolean v){r.enabled=v;return this;}
        public Builder createdAt(LocalDateTime v){r.createdAt=v;return this;} public UserProfileResponse build(){return r;}
    }
    public Long getId(){return id;} public String getFullName(){return fullName;} public String getEmail(){return email;}
    public String getPhone(){return phone;} public List<String> getRoles(){return roles;} public Boolean getEnabled(){return enabled;}
    public String getAvatarDataUrl(){return avatarDataUrl;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
