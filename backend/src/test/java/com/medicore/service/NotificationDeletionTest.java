package com.medicore.service;

import com.medicore.entity.Notification;
import com.medicore.entity.User;
import com.medicore.repository.NotificationRepository;
import com.medicore.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NotificationDeletionTest {
    private final UserDetailsImpl currentUser = new UserDetailsImpl(7L, "User", "user@example.com", "", List.of());

    @Test
    void anotherUsersNotificationCannotBeDeleted() {
        NotificationRepository repository = mock(NotificationRepository.class);
        User owner = new User(); owner.setId(9L);
        Notification notification = new Notification(); notification.setUser(owner);
        when(repository.findById(1L)).thenReturn(Optional.of(notification));

        assertThatThrownBy(() -> new NotificationService(repository).deleteOne(1L, currentUser))
                .isInstanceOf(AccessDeniedException.class);
        verify(repository, never()).delete(any(Notification.class));
    }

    @Test
    void selectionIsCheckedBeforeAnythingIsDeleted() {
        NotificationRepository repository = mock(NotificationRepository.class);
        User mine = new User(); mine.setId(7L);
        User other = new User(); other.setId(9L);
        Notification first = new Notification(); first.setUser(mine);
        Notification second = new Notification(); second.setUser(other);
        when(repository.findAllById(any())).thenReturn(List.of(first, second));

        assertThatThrownBy(() -> new NotificationService(repository).deleteSelected(List.of(1L, 2L), currentUser))
                .isInstanceOf(AccessDeniedException.class);
        verify(repository, never()).deleteAll(any(Iterable.class));
    }

    @Test
    void ownedSelectionCanBeDeletedTogether() {
        NotificationRepository repository = mock(NotificationRepository.class);
        User owner = new User(); owner.setId(7L);
        Notification first = new Notification(); first.setUser(owner);
        Notification second = new Notification(); second.setUser(owner);
        when(repository.findAllById(any())).thenReturn(List.of(first, second));

        new NotificationService(repository).deleteSelected(List.of(1L, 2L), currentUser);

        verify(repository).deleteAll(List.of(first, second));
    }

    @Test
    void clearAllIsScopedToSignedInUser() {
        NotificationRepository repository = mock(NotificationRepository.class);
        new NotificationService(repository).clearAll(currentUser);
        verify(repository).deleteByUserId(7L);
    }

    @Test
    void markAllReadOnlyUpdatesTheSignedInUsersUnreadNotifications() {
        NotificationRepository repository = mock(NotificationRepository.class);
        Notification unread = new Notification(); unread.setIsRead(false);
        when(repository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(7L)).thenReturn(List.of(unread));

        new NotificationService(repository).markAllRead(currentUser);

        assertThat(unread.getIsRead()).isTrue();
        verify(repository).findByUserIdAndIsReadFalseOrderByCreatedAtDesc(7L);
        verify(repository).saveAll(List.of(unread));
    }
}
