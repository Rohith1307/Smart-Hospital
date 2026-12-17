package com.medicore.controller;

import com.medicore.dto.response.ApiResponse;
import com.medicore.dto.response.StaffApplicationResponse;
import com.medicore.service.StaffAccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/staff")
public class AdminStaffController {
    private final StaffAccountService staff;

    public AdminStaffController(StaffAccountService staff) { this.staff = staff; }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<StaffApplicationResponse>>> pending() {
        return ResponseEntity.ok(ApiResponse.success(staff.pending()));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<String>> approve(@PathVariable Long id) {
        staff.approve(id);
        return ResponseEntity.ok(ApiResponse.success("Staff account approved"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> reject(@PathVariable Long id) {
        staff.reject(id);
        return ResponseEntity.ok(ApiResponse.success("Staff account request rejected"));
    }
}
