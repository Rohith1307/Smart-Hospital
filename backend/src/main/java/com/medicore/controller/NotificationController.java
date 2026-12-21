package com.medicore.controller;

import com.medicore.dto.request.NotificationSelectionRequest;
import com.medicore.dto.response.ApiResponse;
import com.medicore.security.UserDetailsImpl;
import com.medicore.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notifications;

    public NotificationController(NotificationService notifications) { this.notifications = notifications; }

    @PutMapping("/read-all")
    public ResponseEntity<ApiResponse<String>> markAllRead(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        notifications.markAllRead(currentUser);
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteOne(@PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        notifications.deleteOne(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Notification deleted"));
    }

    @PostMapping("/delete-selected")
    public ResponseEntity<ApiResponse<String>> deleteSelected(@Valid @RequestBody NotificationSelectionRequest request,
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        notifications.deleteSelected(request.ids(), currentUser);
        return ResponseEntity.ok(ApiResponse.success("Selected notifications deleted"));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<String>> clearAll(@AuthenticationPrincipal UserDetailsImpl currentUser) {
        notifications.clearAll(currentUser);
        return ResponseEntity.ok(ApiResponse.success("All notifications cleared"));
    }
}
