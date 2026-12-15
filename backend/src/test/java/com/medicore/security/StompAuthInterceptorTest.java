package com.medicore.security;

import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StompAuthInterceptorTest {
    private final JwtUtils jwt = new JwtUtils() {
        @Override public boolean validateJwtToken(String token) { return "valid".equals(token); }
        @Override public String getEmailFromJwtToken(String token) { return "doctor@example.com"; }
    };
    private final UserDetailsServiceImpl users = new UserDetailsServiceImpl(null) {
        @Override public UserDetails loadUserByUsername(String email) {
            return user("ROLE_DOCTOR");
        }
    };
    private final StompAuthInterceptor interceptor = new StompAuthInterceptor(jwt, users);

    private UserDetails user(String role) {
        return new UserDetailsImpl(4L, "Doctor", "doctor@example.com", "",
                List.of(new SimpleGrantedAuthority(role)));
    }

    private Message<byte[]> message(StompHeaderAccessor accessor) {
        accessor.setLeaveMutable(true);
        return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    }

    @Test
    void connectRequiresValidBearerToken() {
        StompHeaderAccessor missing = StompHeaderAccessor.create(StompCommand.CONNECT);
        assertThatThrownBy(() -> interceptor.preSend(message(missing), null))
                .isInstanceOf(AccessDeniedException.class);

        StompHeaderAccessor invalid = StompHeaderAccessor.create(StompCommand.CONNECT);
        invalid.addNativeHeader("Authorization", "Bearer invalid");
        assertThatThrownBy(() -> interceptor.preSend(message(invalid), null))
                .isInstanceOf(AccessDeniedException.class);

        StompHeaderAccessor valid = StompHeaderAccessor.create(StompCommand.CONNECT);
        valid.addNativeHeader("Authorization", "Bearer valid");
        interceptor.preSend(message(valid), null);
        assertThat(valid.getUser()).isInstanceOf(UsernamePasswordAuthenticationToken.class);
        assertThat(valid.getUser().getName()).isEqualTo("doctor@example.com");
    }

    @Test
    void disabledAccountCannotOpenWebSocketConnection() {
        UserDetailsServiceImpl disabledUsers = new UserDetailsServiceImpl(null) {
            @Override public UserDetails loadUserByUsername(String email) {
                return new UserDetailsImpl(4L, "Doctor", email, "",
                        List.of(new SimpleGrantedAuthority("ROLE_DOCTOR")), false);
            }
        };
        StompAuthInterceptor disabledInterceptor = new StompAuthInterceptor(jwt, disabledUsers);
        StompHeaderAccessor connect = StompHeaderAccessor.create(StompCommand.CONNECT);
        connect.addNativeHeader("Authorization", "Bearer valid");

        assertThatThrownBy(() -> disabledInterceptor.preSend(message(connect), null))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void onlyStaffCanSubscribeToQueue() {
        StompHeaderAccessor patient = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        patient.setDestination("/topic/queue");
        patient.setUser(new UsernamePasswordAuthenticationToken(user("ROLE_PATIENT"), null,
                user("ROLE_PATIENT").getAuthorities()));
        assertThatThrownBy(() -> interceptor.preSend(message(patient), null))
                .isInstanceOf(AccessDeniedException.class);

        StompHeaderAccessor doctor = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        doctor.setDestination("/topic/queue");
        doctor.setUser(new UsernamePasswordAuthenticationToken(user("ROLE_DOCTOR"), null,
                user("ROLE_DOCTOR").getAuthorities()));
        assertThat(interceptor.preSend(message(doctor), null)).isNotNull();
    }

    @Test
    void authenticatedUserCanOnlySubscribeToTheirNotificationDestination() {
        StompHeaderAccessor notification = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        notification.setDestination("/user/queue/notifications");
        notification.setUser(new UsernamePasswordAuthenticationToken(user("ROLE_PATIENT"), null,
                user("ROLE_PATIENT").getAuthorities()));
        assertThat(interceptor.preSend(message(notification), null)).isNotNull();

        StompHeaderAccessor other = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        other.setDestination("/queue/notifications");
        other.setUser(notification.getUser());
        assertThatThrownBy(() -> interceptor.preSend(message(other), null))
                .isInstanceOf(AccessDeniedException.class);
    }
}
