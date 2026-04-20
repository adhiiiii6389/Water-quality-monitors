package com.wqm.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ThresholdDTO(
        Long id,
        @NotNull Long lineId,
        BigDecimal phMin,
        BigDecimal phMax,
        BigDecimal turbidityMax,
        BigDecimal conductivityMin,
        BigDecimal conductivityMax
) {
}
