package com.wqm.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LineMetricDTO(
        Long lineId,
        String lineName,
        String location,
        BigDecimal latestPh,
        BigDecimal latestTurbidity,
        BigDecimal latestConductivity,
        boolean phAlert,
        boolean turbidityAlert,
        boolean conductivityAlert,
        boolean healthOk,
        LocalDateTime lastReading
) {
}
