package com.wqm.controller;

import com.wqm.dto.LineDTO;
import com.wqm.service.LineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/lines")
@RequiredArgsConstructor
public class LineController {

    private final LineService lineService;

    @GetMapping
    public List<LineDTO> getAll() {
        return lineService.findAll();
    }

    @GetMapping("/{id}")
    public LineDTO getById(@PathVariable Long id) {
        return lineService.findById(id);
    }

    @PostMapping
    public ResponseEntity<LineDTO> create(@Valid @RequestBody LineDTO dto) {
        return ResponseEntity.ok(lineService.create(dto));
    }

    @PutMapping("/{id}")
    public LineDTO update(@PathVariable Long id, @Valid @RequestBody LineDTO dto) {
        return lineService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        lineService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
