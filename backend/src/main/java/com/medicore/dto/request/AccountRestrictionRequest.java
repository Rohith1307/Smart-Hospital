package com.medicore.dto.request;

import jakarta.validation.constraints.Size;

public record AccountRestrictionRequest(boolean restricted, @Size(max = 500) String reason) {}
