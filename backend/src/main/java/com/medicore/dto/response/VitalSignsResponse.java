package com.medicore.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class VitalSignsResponse {
    private Long id;
    private Long patientId;
    private String patientName;
    private String recordedByName;
    private Double temperature;
    private Integer heartRate;
    private String bloodPressure;
    private Integer oxygenSaturation;
    private Integer respiratoryRate;
    private Double weight;
    private Double height;
    private Double bmi;
    private String source;
    private String notes;
    private LocalDateTime recordedAt;
    private LocalDateTime createdAt;
}
