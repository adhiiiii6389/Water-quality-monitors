package com.wqm.repository;

import com.wqm.entity.QualityReading;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface QualityReadingRepository extends JpaRepository<QualityReading, Long> {

    @Query("SELECT r FROM QualityReading r WHERE r.line.id = :lineId ORDER BY r.ts DESC")
    List<QualityReading> findLatestByLineId(@Param("lineId") Long lineId, Pageable pageable);

    List<QualityReading> findAllByLineIdAndTsBetweenOrderByTsAsc(Long lineId, LocalDateTime from, LocalDateTime to);

    @Query(value = """
            SELECT DATE(ts) as day,
                   AVG(ph) as avg_ph,
                   AVG(turbidity) as avg_turbidity,
                   AVG(conductivity) as avg_conductivity
            FROM quality_readings
            WHERE line_id = :lineId AND ts >= :from
            GROUP BY DATE(ts)
            ORDER BY DATE(ts) ASC
            """, nativeQuery = true)
    List<Object[]> findDailyAggregates(@Param("lineId") Long lineId, @Param("from") LocalDateTime from);
}
