package com.medicore.dto.response;

import java.time.LocalDateTime;

public record NursePatientHistoryResponse(Long patientId, String patientName, LocalDateTime lastCaredAt) {}
