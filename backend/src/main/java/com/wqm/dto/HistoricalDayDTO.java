package com.wqm.dto;

import java.math.BigDecimal;

public record HistoricalDayDTO(String day, BigDecimal avgPh, BigDecimal avgTurbidity, BigDecimal avgConductivity) {
}
