package com.medicore.security;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class StompAuthInterceptor implements ChannelInterceptor {
    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImpl userDetailsService;

    public StompAuthInterceptor(JwtUtils jwtUtils, UserDetailsServiceImpl userDetailsService) {
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) return message;

        if (accessor.getCommand() == StompCommand.CONNECT) {
            String header = accessor.getFirstNativeHeader("Authorization");
            if (header == null || !header.startsWith("Bearer ")) {
                throw new AccessDeniedException("WebSocket authentication required");
            }
            String token = header.substring(7);
            if (!jwtUtils.validateJwtToken(token)) {
                throw new AccessDeniedException("Invalid WebSocket token");
            }
            UserDetails user = userDetailsService.loadUserByUsername(jwtUtils.getEmailFromJwtToken(token));
            if (!user.isEnabled()) throw new AccessDeniedException("This account is disabled");
            accessor.setUser(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
        } else if (accessor.getCommand() == StompCommand.SUBSCRIBE) {
            if (!(accessor.getUser() instanceof Authentication auth) || !auth.isAuthenticated()) {
                throw new AccessDeniedException("WebSocket authentication required");
            }
            String destination = accessor.getDestination();
            if ("/topic/queue".equals(destination)) {
                boolean staff = auth.getAuthorities().stream().anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_DOCTOR")
                        || authority.getAuthority().equals("ROLE_NURSE")
                        || authority.getAuthority().equals("ROLE_ADMIN"));
                if (!staff) throw new AccessDeniedException("Queue subscription requires staff access");
            } else if (!"/user/queue/notifications".equals(destination)) {
                throw new AccessDeniedException("Subscription not allowed");
            }
        } else if (accessor.getCommand() == StompCommand.SEND) {
            throw new AccessDeniedException("Client messages are not supported");
        }
        return message;
    }
}
