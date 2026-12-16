package com.medicore.dto.response;
import java.util.List;
public class AuthResponse {
    private String token,type="Bearer",fullName,email,avatarDataUrl;
    private Long id;
    private List<String> roles;
    public AuthResponse(){}
    public static Builder builder(){return new Builder();}
    public static class Builder{
        private final AuthResponse r=new AuthResponse();
        public Builder token(String v){r.token=v;return this;} public Builder type(String v){r.type=v;return this;}
        public Builder id(Long v){r.id=v;return this;} public Builder fullName(String v){r.fullName=v;return this;}
        public Builder email(String v){r.email=v;return this;} public Builder roles(List<String> v){r.roles=v;return this;}
        public Builder avatarDataUrl(String v){r.avatarDataUrl=v;return this;}
        public AuthResponse build(){return r;}
    }
    public String getToken(){return token;} public String getType(){return type;}
    public Long getId(){return id;} public String getFullName(){return fullName;}
    public String getEmail(){return email;} public List<String> getRoles(){return roles;}
    public String getAvatarDataUrl(){return avatarDataUrl;}
}
