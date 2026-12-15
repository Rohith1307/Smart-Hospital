package com.medicore.security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.medicore.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class UserDetailsImpl implements UserDetails {
    private final Long id;
    private final String fullName;
    private final String email;
    @JsonIgnore private final String password;
    private final Collection<? extends GrantedAuthority> authorities;
    private final boolean enabled;

    public UserDetailsImpl(Long id, String fullName, String email, String password,
                           Collection<? extends GrantedAuthority> authorities) {
        this(id, fullName, email, password, authorities, true);
    }

    public UserDetailsImpl(Long id, String fullName, String email, String password,
                           Collection<? extends GrantedAuthority> authorities, boolean enabled) {
        this.id = id; this.fullName = fullName; this.email = email;
        this.password = password; this.authorities = authorities; this.enabled = enabled;
    }

    public static UserDetailsImpl build(User user) {
        List<GrantedAuthority> auths = user.getRoles().stream()
                .map(r -> new SimpleGrantedAuthority(r.getName().name()))
                .collect(Collectors.toList());
        return new UserDetailsImpl(user.getId(), user.getFullName(),
                user.getEmail(), user.getPassword(), auths, Boolean.TRUE.equals(user.getEnabled()));
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    @Override public String getUsername() { return email; }
    @Override public String getPassword() { return password; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return enabled; }
}
