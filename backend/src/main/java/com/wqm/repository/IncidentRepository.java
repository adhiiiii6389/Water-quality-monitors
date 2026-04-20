package com.wqm.repository;

import com.wqm.entity.Incident;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    List<Incident> findByLineIdOrderByCreatedAtDesc(Long lineId);
    List<Incident> findByStatusOrderByCreatedAtDesc(String status);
    long countByStatus(String status);
}
