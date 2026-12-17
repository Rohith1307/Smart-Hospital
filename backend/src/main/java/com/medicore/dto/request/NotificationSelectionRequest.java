package com.medicore.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record NotificationSelectionRequest(
        @NotEmpty @Size(max = 100) List<@NotNull Long> ids
) {}
