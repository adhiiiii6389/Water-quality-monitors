package com.wqm.service;

import com.wqm.dto.IncidentDTO;
import com.wqm.entity.Incident;
import com.wqm.exception.ResourceNotFoundException;
import com.wqm.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final LineService lineService;

    public List<IncidentDTO> findAll(String status) {
        List<Incident> incidents = status == null || status.isBlank()
                ? incidentRepository.findAll().stream().sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt())).toList()
                : incidentRepository.findByStatusOrderByCreatedAtDesc(status);
        return incidents.stream().map(this::toDto).toList();
    }

    public IncidentDTO create(IncidentDTO dto) {
        Incident incident = Incident.builder()
                .line(lineService.getEntity(dto.lineId()))
                .type(dto.type())
                .status(dto.status() == null || dto.status().isBlank() ? "Active" : dto.status())
                .assignedTo(dto.assignedTo())
                .notes(dto.notes())
                .resolvedAt("Resolved".equalsIgnoreCase(dto.status()) ? LocalDateTime.now() : null)
                .build();
        return toDto(incidentRepository.save(incident));
    }

    public IncidentDTO update(Long id, IncidentDTO dto) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found: " + id));
        if (dto.type() != null && !dto.type().isBlank()) {
            incident.setType(dto.type());
        }
        if (dto.status() != null && !dto.status().isBlank()) {
            incident.setStatus(dto.status());
            incident.setResolvedAt("Resolved".equalsIgnoreCase(dto.status()) ? LocalDateTime.now() : incident.getResolvedAt());
        }
        if (dto.assignedTo() != null) {
            incident.setAssignedTo(dto.assignedTo());
        }
        if (dto.notes() != null) {
            incident.setNotes(dto.notes());
        }
        return toDto(incidentRepository.save(incident));
    }

    public List<IncidentDTO> findByLineId(Long lineId) {
        return incidentRepository.findByLineIdOrderByCreatedAtDesc(lineId).stream().map(this::toDto).toList();
    }

    public long countActive() {
        return incidentRepository.countByStatus("Active");
    }

    public List<Incident> findActiveEntities() {
        return incidentRepository.findByStatusOrderByCreatedAtDesc("Active");
    }

    public IncidentDTO toDto(Incident incident) {
        return new IncidentDTO(
                incident.getId(),
                incident.getLine().getId(),
                incident.getType(),
                incident.getStatus(),
                incident.getAssignedTo(),
                incident.getNotes(),
                incident.getCreatedAt(),
                incident.getResolvedAt()
        );
    }
}
