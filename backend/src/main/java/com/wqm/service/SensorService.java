package com.wqm.service;

import com.wqm.dto.SensorDTO;
import com.wqm.entity.Line;
import com.wqm.entity.WaterSensor;
import com.wqm.exception.ResourceNotFoundException;
import com.wqm.repository.WaterSensorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SensorService {

    private final WaterSensorRepository waterSensorRepository;
    private final LineService lineService;

    public List<SensorDTO> findAllByLineId(Long lineId) {
        return waterSensorRepository.findByLineId(lineId).stream().map(this::toDto).toList();
    }

    public SensorDTO findByLineIdAndSensorId(Long lineId, Long sensorId) {
        return toDto(getEntity(lineId, sensorId));
    }

    public WaterSensor getEntity(Long lineId, Long sensorId) {
        return waterSensorRepository.findByIdAndLineId(sensorId, lineId)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor not found: " + sensorId));
    }

    public SensorDTO create(Long lineId, SensorDTO dto) {
        Line line = lineService.getEntity(lineId);
        WaterSensor sensor = WaterSensor.builder()
                .line(line)
                .sensorCode(dto.sensorCode())
                .type(dto.type())
                .build();
        return toDto(waterSensorRepository.save(sensor));
    }

    public void delete(Long lineId, Long sensorId) {
        waterSensorRepository.delete(getEntity(lineId, sensorId));
    }

    public long countByLineId(Long lineId) {
        return waterSensorRepository.countByLineId(lineId);
    }

    public long countAll() {
        return waterSensorRepository.count();
    }

    public SensorDTO toDto(WaterSensor sensor) {
        return new SensorDTO(sensor.getId(), sensor.getLine().getId(), sensor.getSensorCode(), sensor.getType());
    }
}
