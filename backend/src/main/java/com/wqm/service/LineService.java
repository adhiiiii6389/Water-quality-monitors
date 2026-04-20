package com.wqm.service;

import com.wqm.dto.LineDTO;
import com.wqm.entity.Line;
import com.wqm.exception.ResourceNotFoundException;
import com.wqm.repository.LineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LineService {

    private final LineRepository lineRepository;

    public List<LineDTO> findAll() {
        return lineRepository.findAll().stream().map(this::toDto).toList();
    }

    public LineDTO findById(Long id) {
        return toDto(getEntity(id));
    }

    public Line getEntity(Long id) {
        return lineRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Line not found: " + id));
    }

    public LineDTO create(LineDTO dto) {
        Line line = Line.builder()
                .name(dto.name())
                .location(dto.location())
                .active(dto.active() == null || dto.active())
                .build();
        return toDto(lineRepository.save(line));
    }

    public LineDTO update(Long id, LineDTO dto) {
        Line line = getEntity(id);
        line.setName(dto.name());
        line.setLocation(dto.location());
        if (dto.active() != null) {
            line.setActive(dto.active());
        }
        return toDto(lineRepository.save(line));
    }

    public void delete(Long id) {
        lineRepository.delete(getEntity(id));
    }

    public LineDTO toDto(Line line) {
        return new LineDTO(line.getId(), line.getName(), line.getLocation(), line.getActive());
    }
}
