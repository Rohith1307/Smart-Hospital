package com.medicore.security;

import com.medicore.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;

class DisabledAccountAuthenticationTest {
    @Test
    void disabledUserDetailsCannotAuthenticate() {
        User user = new User();
        user.setId(5L);
        user.setEmail("disabled@example.com");
        user.setEnabled(false);

        assertThat(UserDetailsImpl.build(user).isEnabled()).isFalse();
    }

    @Test
    void existingJwtDoesNotRestoreDisabledAccountAccess() throws Exception {
        JwtUtils jwt = new JwtUtils() {
            @Override public boolean validateJwtToken(String token) { return true; }
            @Override public String getEmailFromJwtToken(String token) { return "disabled@example.com"; }
        };
        UserDetailsServiceImpl users = new UserDetailsServiceImpl(null) {
            @Override public UserDetails loadUserByUsername(String email) {
                return new UserDetailsImpl(5L, "Disabled", email, "", java.util.List.of(), false);
            }
        };
        JwtAuthFilter filter = new JwtAuthFilter(jwt, users);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer existing-token");
        SecurityContextHolder.clearContext();
        try {
            filter.doFilterInternal(request, new MockHttpServletResponse(), (req, response) ->
                    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
