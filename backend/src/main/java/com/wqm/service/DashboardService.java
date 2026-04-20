package com.wqm.service;

import com.wqm.dto.DashboardStatusDTO;
import com.wqm.dto.LineMetricDTO;
import com.wqm.entity.Line;
import com.wqm.entity.QualityReading;
import com.wqm.entity.Threshold;
import com.wqm.repository.IncidentRepository;
import com.wqm.repository.LineRepository;
import com.wqm.repository.QualityReadingRepository;
import com.wqm.repository.WaterSensorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final LineRepository lineRepository;
    private final QualityReadingRepository readingRepository;
    private final ThresholdService thresholdService;
    private final IncidentRepository incidentRepository;
    private final WaterSensorRepository sensorRepository;

    public DashboardStatusDTO getDashboardStatus() {
        List<LineMetricDTO> lines = new ArrayList<>();
        for (Line line : lineRepository.findAll()) {
            List<QualityReading> latestList = readingRepository.findLatestByLineId(line.getId(), PageRequest.of(0, 1));
            Threshold threshold;
            try {
                threshold = thresholdService.getEntity(line.getId());
            } catch (Exception ignored) {
                threshold = null;
            }
            QualityReading latest = latestList.isEmpty() ? null : latestList.getFirst();
            lines.add(buildMetric(line, latest, threshold));
        }
        return new DashboardStatusDTO(
                lines,
                incidentRepository.countByStatus("Active"),
                sensorRepository.count(),
                LocalDateTime.now().toString()
        );
    }

    private LineMetricDTO buildMetric(Line line, QualityReading latest, Threshold threshold) {
        BigDecimal latestPh = latest == null ? BigDecimal.ZERO : latest.getPh();
        BigDecimal latestTurbidity = latest == null ? BigDecimal.ZERO : latest.getTurbidity();
        BigDecimal latestConductivity = latest == null ? BigDecimal.ZERO : latest.getConductivity();
        boolean phAlert = threshold != null && latestPh != null && (latestPh.compareTo(threshold.getPhMin()) < 0 || latestPh.compareTo(threshold.getPhMax()) > 0);
        boolean turbidityAlert = threshold != null && latestTurbidity != null && threshold.getTurbidityMax() != null && latestTurbidity.compareTo(threshold.getTurbidityMax()) > 0;
        boolean conductivityAlert = threshold != null && latestConductivity != null && (latestConductivity.compareTo(threshold.getConductivityMin()) < 0 || latestConductivity.compareTo(threshold.getConductivityMax()) > 0);
        return new LineMetricDTO(
                line.getId(),
                line.getName(),
                line.getLocation(),
                latestPh,
                latestTurbidity,
                latestConductivity,
                phAlert,
                turbidityAlert,
                conductivityAlert,
                !(phAlert || turbidityAlert || conductivityAlert),
                latest == null ? null : latest.getTs()
        );
    }
}
