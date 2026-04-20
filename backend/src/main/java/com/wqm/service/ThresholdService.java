package com.wqm.service;

import com.wqm.dto.ThresholdDTO;
import com.wqm.entity.Threshold;
import com.wqm.exception.ResourceNotFoundException;
import com.wqm.repository.ThresholdRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ThresholdService {

    private final ThresholdRepository thresholdRepository;
    private final LineService lineService;

    public ThresholdDTO getByLineId(Long lineId) {
        return toDto(getEntity(lineId));
    }

    public Threshold getEntity(Long lineId) {
        return thresholdRepository.findByLineId(lineId)
                .orElseThrow(() -> new ResourceNotFoundException("Threshold not found for line: " + lineId));
    }

    public ThresholdDTO upsert(Long lineId, ThresholdDTO dto) {
        Threshold threshold = thresholdRepository.findByLineId(lineId).orElseGet(Threshold::new);
        threshold.setLine(lineService.getEntity(lineId));
        threshold.setPhMin(defaultIfNull(dto.phMin(), BigDecimal.valueOf(6.5)));
        threshold.setPhMax(defaultIfNull(dto.phMax(), BigDecimal.valueOf(8.5)));
        threshold.setTurbidityMax(defaultIfNull(dto.turbidityMax(), BigDecimal.valueOf(50.0)));
        threshold.setConductivityMin(defaultIfNull(dto.conductivityMin(), BigDecimal.valueOf(100.0)));
        threshold.setConductivityMax(defaultIfNull(dto.conductivityMax(), BigDecimal.valueOf(500.0)));
        return toDto(thresholdRepository.save(threshold));
    }

    private BigDecimal defaultIfNull(BigDecimal value, BigDecimal fallback) {
        return value == null ? fallback : value;
    }

    public ThresholdDTO toDto(Threshold threshold) {
        return new ThresholdDTO(
                threshold.getId(),
                threshold.getLine().getId(),
                threshold.getPhMin(),
                threshold.getPhMax(),
                threshold.getTurbidityMax(),
                threshold.getConductivityMin(),
                threshold.getConductivityMax()
        );
    }
}
