package com.wqm.repository;

import com.wqm.entity.WaterSensor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WaterSensorRepository extends JpaRepository<WaterSensor, Long> {
    List<WaterSensor> findByLineId(Long lineId);

    Optional<WaterSensor> findByIdAndLineId(Long id, Long lineId);

    long countByLineId(Long lineId);
}
