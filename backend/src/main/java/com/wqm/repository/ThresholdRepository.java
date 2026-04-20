package com.wqm.repository;

import com.wqm.entity.Threshold;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ThresholdRepository extends JpaRepository<Threshold, Long> {
    Optional<Threshold> findByLineId(Long lineId);
}
