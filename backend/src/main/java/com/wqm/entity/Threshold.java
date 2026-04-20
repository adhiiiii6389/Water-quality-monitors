package com.wqm.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "thresholds")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Threshold {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "line_id", nullable = false, unique = true)
    private Line line;

    @Column(name = "ph_min", precision = 5, scale = 2)
    private BigDecimal phMin;

    @Column(name = "ph_max", precision = 5, scale = 2)
    private BigDecimal phMax;

    @Column(name = "turbidity_max", precision = 8, scale = 2)
    private BigDecimal turbidityMax;

    @Column(name = "conductivity_min", precision = 8, scale = 2)
    private BigDecimal conductivityMin;

    @Column(name = "conductivity_max", precision = 8, scale = 2)
    private BigDecimal conductivityMax;
}
