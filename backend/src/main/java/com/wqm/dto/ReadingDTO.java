package com.wqm.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ReadingDTO(
        @NotNull Long sensorId,
        @NotNull @DecimalMin("0.0") BigDecimal ph,
        @NotNull @DecimalMin("0.0") BigDecimal turbidity,
        @NotNull @DecimalMin("0.0") BigDecimal conductivity
) {
}
