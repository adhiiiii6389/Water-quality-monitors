package com.wqm.service;

import com.wqm.entity.Line;
import com.wqm.entity.QualityReading;
import com.wqm.entity.Threshold;
import com.wqm.entity.WaterSensor;
import com.wqm.repository.IncidentRepository;
import com.wqm.repository.QualityReadingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;

class QualityServiceTest {

    @Test
    void returnsEmptyViolationsWhenNoReadingsExist() {
        QualityReadingRepository readingRepository = mock(QualityReadingRepository.class);
        ThresholdService thresholdService = mock(ThresholdService.class);
        LineService lineService = mock(LineService.class);
        IncidentRepository incidentRepository = mock(IncidentRepository.class);
        QualityService service = new QualityService(readingRepository, thresholdService, lineService, incidentRepository);

        when(readingRepository.findLatestByLineId(1L, PageRequest.of(0, 1))).thenReturn(List.of());

        List<?> result = service.checkAndAutoCreateIncidents(1L);

        verifyNoInteractions(thresholdService, lineService, incidentRepository);
        org.junit.jupiter.api.Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void createsIncidentsForViolations() {
        QualityReadingRepository readingRepository = mock(QualityReadingRepository.class);
        ThresholdService thresholdService = mock(ThresholdService.class);
        LineService lineService = mock(LineService.class);
        IncidentRepository incidentRepository = mock(IncidentRepository.class);
        QualityService service = new QualityService(readingRepository, thresholdService, lineService, incidentRepository);

        Line line = Line.builder().id(1L).name("L1").location("Zone").active(true).build();
        WaterSensor sensor = WaterSensor.builder().id(1L).line(line).sensorCode("WS-001").type("pH").build();
        QualityReading reading = QualityReading.builder().id(1L).line(line).sensor(sensor)
                .ph(BigDecimal.valueOf(9.0)).turbidity(BigDecimal.valueOf(60.0)).conductivity(BigDecimal.valueOf(600.0)).build();
        Threshold threshold = Threshold.builder().line(line)
                .phMin(BigDecimal.valueOf(6.5)).phMax(BigDecimal.valueOf(8.5))
                .turbidityMax(BigDecimal.valueOf(50.0))
                .conductivityMin(BigDecimal.valueOf(100.0)).conductivityMax(BigDecimal.valueOf(500.0)).build();

        when(readingRepository.findLatestByLineId(1L, PageRequest.of(0, 1))).thenReturn(List.of(reading));
        when(thresholdService.getEntity(1L)).thenReturn(threshold);
        when(lineService.getEntity(1L)).thenReturn(line);

        List<?> result = service.checkAndAutoCreateIncidents(1L);

        verify(incidentRepository, times(3)).save(any());
        org.junit.jupiter.api.Assertions.assertEquals(3, result.size());
    }
}
