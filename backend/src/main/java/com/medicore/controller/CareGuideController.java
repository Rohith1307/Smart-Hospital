package com.medicore.controller;

import com.medicore.dto.request.CareGuideRequest;
import com.medicore.dto.response.ApiResponse;
import com.medicore.dto.response.CareGuideResponse;
import com.medicore.integration.AiServiceClient;
import com.medicore.security.UserDetailsImpl;
import com.medicore.service.CareGuideFallback;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClientException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/care-guide")
public class CareGuideController {
    private static final Logger log = LoggerFactory.getLogger(CareGuideController.class);
    private final AiServiceClient aiService;

    public CareGuideController(AiServiceClient aiService) { this.aiService = aiService; }

    @PostMapping("/chat")
    @PreAuthorize("hasAnyRole('PATIENT','DOCTOR','NURSE')")
    public ResponseEntity<ApiResponse<CareGuideResponse>> chat(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @Valid @RequestBody CareGuideRequest request) {
        String role = currentUser.getAuthorities().stream().map(a -> a.getAuthority())
                .filter(a -> a.equals("ROLE_PATIENT") || a.equals("ROLE_DOCTOR") || a.equals("ROLE_NURSE"))
                .findFirst().orElseThrow();
        String workspaceRole = role.substring(5).toLowerCase();
        try {
            return ResponseEntity.ok(ApiResponse.success(aiService.chat(request.getMessage(), workspaceRole,
                    request.isAllowOnline(), request.getHistory())));
        } catch (WebClientException | IllegalStateException e) {
            log.warn("Care Guide AI service unavailable: {}", e.getClass().getSimpleName());
            return ResponseEntity.ok(ApiResponse.success(CareGuideFallback.answer(request.getMessage(), workspaceRole)));
        }
    }

    @GetMapping("/capabilities")
    @PreAuthorize("hasAnyRole('PATIENT','DOCTOR','NURSE')")
    public ResponseEntity<ApiResponse<java.util.Map<String, Boolean>>> capabilities() {
        try {
            return ResponseEntity.ok(ApiResponse.success(java.util.Map.of("onlineAvailable", aiService.isOnlineChatAvailable())));
        } catch (WebClientException | IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.success(java.util.Map.of("onlineAvailable", false)));
        }
    }
}
