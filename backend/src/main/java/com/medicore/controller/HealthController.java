package com.medicore.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/triage")
@Tag(name="Health")
public class HealthController {
    @GetMapping("/health")
    @Operation(summary="Service health check")
    public ResponseEntity<Map<String,Object>> health() {
        return ResponseEntity.ok(Map.of("status","UP","service","medicore-backend","timestamp",LocalDateTime.now().toString()));
    }
}
