package com.wqm.controller;

import com.wqm.dto.HistoricalDayDTO;
import com.wqm.dto.ReadingDTO;
import com.wqm.dto.ViolationDTO;
import com.wqm.service.ReadingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/lines/{lineId}")
@RequiredArgsConstructor
public class ReadingController {

    private final ReadingService readingService;

    @PostMapping("/readings")
    public ResponseEntity<Map<String, Object>> ingest(@PathVariable Long lineId, @Valid @RequestBody ReadingDTO dto) {
        ReadingService.ReadingResult result = readingService.ingestReading(lineId, dto);
        return ResponseEntity.ok(Map.of(
                "reading", result.reading(),
                "violations", result.violations()
        ));
    }

    @GetMapping("/historical")
    public List<HistoricalDayDTO> historical(@PathVariable Long lineId, @RequestParam(defaultValue = "7") int days) {
        return readingService.getDailyHistory(lineId, days);
    }
}
