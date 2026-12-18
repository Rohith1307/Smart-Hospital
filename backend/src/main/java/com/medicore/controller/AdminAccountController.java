package com.medicore.controller;

import com.medicore.dto.request.AccountRestrictionRequest;
import com.medicore.dto.request.DeleteAccountRequest;
import com.medicore.dto.response.AccountSummaryResponse;
import com.medicore.dto.response.ApiResponse;
import com.medicore.security.UserDetailsImpl;
import com.medicore.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/accounts")
public class AdminAccountController {
    private final AccountService accounts;

    public AdminAccountController(AccountService accounts) { this.accounts = accounts; }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<AccountSummaryResponse>>> search(
            @RequestParam(defaultValue = "") String query, @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(ApiResponse.success(accounts.search(query, page)));
    }

    @PutMapping("/{id}/restriction")
    public ResponseEntity<ApiResponse<AccountSummaryResponse>> setRestriction(
            @PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl administrator,
            @Valid @RequestBody AccountRestrictionRequest request) {
        return ResponseEntity.ok(ApiResponse.success(accounts.setRestriction(id, administrator, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> delete(
            @PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl administrator,
            @Valid @RequestBody DeleteAccountRequest request) {
        accounts.deleteManagedAccount(id, administrator, request);
        return ResponseEntity.ok(ApiResponse.success("Account deleted"));
    }
}
