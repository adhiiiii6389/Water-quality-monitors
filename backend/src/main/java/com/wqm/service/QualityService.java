package com.wqm.service;

import com.wqm.dto.ViolationDTO;
import com.wqm.entity.Incident;
import com.wqm.entity.QualityReading;
import com.wqm.entity.Threshold;
import com.wqm.repository.IncidentRepository;
import com.wqm.repository.QualityReadingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QualityService {

    private final QualityReadingRepository readingRepository;
    private final ThresholdService thresholdService;
    private final LineService lineService;
    private final IncidentRepository incidentRepository;

    public List<ViolationDTO> checkAndAutoCreateIncidents(Long lineId) {
        List<QualityReading> readings = readingRepository.findLatestByLineId(lineId, PageRequest.of(0, 1));
        if (readings.isEmpty()) {
            return List.of();
        }

        QualityReading latest = readings.getFirst();
        Threshold threshold = thresholdService.getEntity(lineId);
        List<ViolationDTO> violations = new ArrayList<>();

        if (isOutside(latest.getPh(), threshold.getPhMin(), threshold.getPhMax())) {
            violations.add(new ViolationDTO("pH", latest.getPh(), "pH out of range: " + latest.getPh()));
        }
        if (latest.getTurbidity() != null && threshold.getTurbidityMax() != null && latest.getTurbidity().compareTo(threshold.getTurbidityMax()) > 0) {
            violations.add(new ViolationDTO("Turbidity", latest.getTurbidity(), "Turbidity spike: " + latest.getTurbidity() + " NTU"));
        }
        if (isOutside(latest.getConductivity(), threshold.getConductivityMin(), threshold.getConductivityMax())) {
            violations.add(new ViolationDTO("Conductivity", latest.getConductivity(), "Conductivity out of range: " + latest.getConductivity() + " µS/cm"));
        }

        for (ViolationDTO violation : violations) {
            Incident incident = Incident.builder()
                    .line(lineService.getEntity(lineId))
                    .type(violation.parameter() + " Anomaly")
                    .status("Active")
                    .assignedTo("System")
                    .notes(violation.message())
                    .build();
            incidentRepository.save(incident);
        }

        return violations;
    }

    private boolean isOutside(BigDecimal value, BigDecimal min, BigDecimal max) {
        if (value == null) {
            return false;
        }
        boolean belowMin = min != null && value.compareTo(min) < 0;
        boolean aboveMax = max != null && value.compareTo(max) > 0;
        return belowMin || aboveMax;
    }
}
