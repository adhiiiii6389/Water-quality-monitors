package com.wqm.controller;

import com.wqm.dto.IncidentDTO;
import com.wqm.service.IncidentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/incidents")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentService incidentService;

    @GetMapping
    public List<IncidentDTO> getAll(@RequestParam(required = false) String status) {
        return incidentService.findAll(status);
    }

    @PostMapping
    public ResponseEntity<IncidentDTO> create(@Valid @RequestBody IncidentDTO dto) {
        return ResponseEntity.ok(incidentService.create(dto));
    }

    @PutMapping("/{id}")
    public IncidentDTO update(@PathVariable Long id, @RequestBody IncidentDTO dto) {
        return incidentService.update(id, dto);
    }

    @GetMapping("/count/active")
    public Map<String, Long> countActive() {
        return Map.of("count", incidentService.countActive());
    }
}
