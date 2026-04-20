package com.wqm.controller;

import com.wqm.dto.ThresholdDTO;
import com.wqm.service.ThresholdService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/lines/{lineId}/thresholds")
@RequiredArgsConstructor
public class ThresholdController {

    private final ThresholdService thresholdService;

    @GetMapping
    public ThresholdDTO getByLine(@PathVariable Long lineId) {
        return thresholdService.getByLineId(lineId);
    }

    @PutMapping
    public ThresholdDTO update(@PathVariable Long lineId, @Valid @RequestBody ThresholdDTO dto) {
        return thresholdService.upsert(lineId, dto);
    }
}
