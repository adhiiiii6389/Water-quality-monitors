package com.wqm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record IncidentDTO(
        Long id,
        @NotNull Long lineId,
        @NotBlank String type,
        String status,
        String assignedTo,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt
) {
}
