package com.wqm.service;

import com.wqm.dto.HistoricalDayDTO;
import com.wqm.dto.ReadingDTO;
import com.wqm.entity.QualityReading;
import com.wqm.entity.WaterSensor;
import com.wqm.exception.ResourceNotFoundException;
import com.wqm.repository.QualityReadingRepository;
import com.wqm.repository.WaterSensorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReadingService {

    private final QualityReadingRepository readingRepository;
    private final WaterSensorRepository sensorRepository;
    private final LineService lineService;
    private final QualityService qualityService;

    public record ReadingResult(QualityReading reading, List<com.wqm.dto.ViolationDTO> violations) {
    }

    public ReadingResult ingestReading(Long lineId, ReadingDTO dto) {
        WaterSensor sensor = sensorRepository.findByIdAndLineId(dto.sensorId(), lineId)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor not found for line: " + lineId));

        QualityReading reading = QualityReading.builder()
                .line(lineService.getEntity(lineId))
                .sensor(sensor)
                .ph(dto.ph())
                .turbidity(dto.turbidity())
                .conductivity(dto.conductivity())
                .build();
        QualityReading saved = readingRepository.save(reading);
        List<com.wqm.dto.ViolationDTO> violations = qualityService.checkAndAutoCreateIncidents(lineId);
        return new ReadingResult(saved, violations);
    }

    public List<HistoricalDayDTO> getDailyHistory(Long lineId, int days) {
        LocalDateTime from = LocalDateTime.now().minusDays(days);
        return readingRepository.findDailyAggregates(lineId, from).stream().map(row -> new HistoricalDayDTO(
                row[0].toString(),
                toBigDecimal(row[1]),
                toBigDecimal(row[2]),
                toBigDecimal(row[3])
        )).toList();
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(value.toString());
    }
}
