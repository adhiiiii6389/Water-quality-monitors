package com.wqm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SensorDTO(Long id, @NotNull Long lineId, @NotBlank String sensorCode, @NotBlank String type) {
}
