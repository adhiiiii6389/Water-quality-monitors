package com.wqm.dto;

import java.math.BigDecimal;

public record ViolationDTO(String parameter, BigDecimal value, String message) {
}
