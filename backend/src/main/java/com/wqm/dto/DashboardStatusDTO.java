package com.wqm.dto;

import java.util.List;

public record DashboardStatusDTO(List<LineMetricDTO> lines, long activeIncidentCount, long totalSensorCount, String systemTime) {
}
