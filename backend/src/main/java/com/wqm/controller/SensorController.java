package com.wqm.controller;

import com.wqm.dto.SensorDTO;
import com.wqm.service.SensorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/lines/{lineId}/sensors")
@RequiredArgsConstructor
public class SensorController {

    private final SensorService sensorService;

    @GetMapping
    public List<SensorDTO> getAll(@PathVariable Long lineId) {
        return sensorService.findAllByLineId(lineId);
    }

    @GetMapping("/{sensorId}")
    public SensorDTO getById(@PathVariable Long lineId, @PathVariable Long sensorId) {
        return sensorService.findByLineIdAndSensorId(lineId, sensorId);
    }

    @PostMapping
    public ResponseEntity<SensorDTO> create(@PathVariable Long lineId, @Valid @RequestBody SensorDTO dto) {
        return ResponseEntity.ok(sensorService.create(lineId, dto));
    }

    @DeleteMapping("/{sensorId}")
    public ResponseEntity<Void> delete(@PathVariable Long lineId, @PathVariable Long sensorId) {
        sensorService.delete(lineId, sensorId);
        return ResponseEntity.noContent().build();
    }
}
