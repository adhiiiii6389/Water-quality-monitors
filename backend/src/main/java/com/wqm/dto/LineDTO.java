package com.wqm.dto;

import jakarta.validation.constraints.NotBlank;

public record LineDTO(Long id, @NotBlank String name, String location, Boolean active) {
}
