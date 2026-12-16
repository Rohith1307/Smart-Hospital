package com.medicore.integration;

import com.medicore.entity.User;
import com.medicore.repository.UserRepository;
import com.medicore.security.UserDetailsImpl;
import com.medicore.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@EnabledIfEnvironmentVariable(named = "MEDICORE_INTEGRATION", matches = "true")
class AvatarIntegrationTest {
    @Autowired private UserRepository users;
    @Autowired private AuthService auth;

    @Test
    void imagePersistsOnAccountAndCanBeRemoved() {
        User user = users.save(User.builder().fullName("Avatar Test")
                .email("avatar-test-rollback@example.com").password("not-used").build());
        var principal = new UserDetailsImpl(user.getId(), user.getFullName(), user.getEmail(), "", List.of());
        String image = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/lV8AAAAASUVORK5CYII=";
        assertThat(auth.updateAvatar(principal, image).getAvatarDataUrl()).isEqualTo(image);
        assertThat(users.findById(user.getId()).orElseThrow().getAvatarDataUrl()).isEqualTo(image);
        assertThat(auth.removeAvatar(principal).getAvatarDataUrl()).isNull();
    }
}
