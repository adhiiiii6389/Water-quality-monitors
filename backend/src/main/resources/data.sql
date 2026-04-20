INSERT IGNORE INTO lines (id, name, location, active, created_at) VALUES
  (1, 'Main Distribution Line', 'Zone A', TRUE, CURRENT_TIMESTAMP),
  (2, 'Secondary Supply Line', 'Zone B', TRUE, CURRENT_TIMESTAMP);

INSERT IGNORE INTO water_sensors (id, line_id, sensor_code, type, installed_at) VALUES
  (1, 1, 'WS-001', 'pH', CURRENT_TIMESTAMP),
  (2, 1, 'WS-002', 'Turbidity', CURRENT_TIMESTAMP),
  (3, 1, 'WS-003', 'Conductivity', CURRENT_TIMESTAMP),
  (4, 2, 'WS-004', 'pH', CURRENT_TIMESTAMP),
  (5, 2, 'WS-005', 'Turbidity', CURRENT_TIMESTAMP),
  (6, 2, 'WS-006', 'Conductivity', CURRENT_TIMESTAMP);

INSERT IGNORE INTO thresholds (id, line_id, ph_min, ph_max, turbidity_max, conductivity_min, conductivity_max) VALUES
  (1, 1, 6.50, 8.50, 50.00, 100.00, 500.00),
  (2, 2, 6.50, 8.50, 50.00, 100.00, 500.00);

INSERT IGNORE INTO incidents (id, line_id, type, status, assigned_to, notes, created_at, resolved_at) VALUES
  (1, 1, 'pH Anomaly', 'Active', 'John Carter', 'pH drift detected', DATE_SUB(NOW(), INTERVAL 2 DAY), NULL),
  (2, 1, 'Turbidity Spike', 'Active', 'Sarah Lin', 'High turbidity in upstream line', DATE_SUB(NOW(), INTERVAL 1 DAY), NULL),
  (3, 2, 'Conductivity Spike', 'Active', 'System', 'Auto-detected conductivity anomaly', NOW(), NULL),
  (4, 2, 'System Error', 'Resolved', 'Sarah Lin', 'Transient telemetry issue', DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
  (5, 1, 'Turbidity Spike', 'Resolved', 'John Carter', 'Resolved after field check', DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY));

WITH RECURSIVE seq AS (
  SELECT 0 AS hour_index
  UNION ALL
  SELECT hour_index + 1 FROM seq WHERE hour_index < 167
)
INSERT IGNORE INTO quality_readings (line_id, sensor_id, ph, turbidity, conductivity, ts)
SELECT
  l.id,
  s.id,
  ROUND(CASE s.type
    WHEN 'pH' THEN 7.4 + (SIN(seq.hour_index / 8.0) * 0.45) + ((seq.hour_index % 9) * 0.01)
    ELSE NULL
  END, 2) AS ph,
  ROUND(CASE s.type
    WHEN 'Turbidity' THEN 25 + (COS(seq.hour_index / 6.0) * 10) + ((seq.hour_index % 7) * 0.4)
    ELSE NULL
  END, 2) AS turbidity,
  ROUND(CASE s.type
    WHEN 'Conductivity' THEN 220 + (SIN(seq.hour_index / 5.0) * 55) + ((seq.hour_index % 11) * 1.5)
    ELSE NULL
  END, 2) AS conductivity,
  DATE_SUB(NOW(), INTERVAL (167 - seq.hour_index) HOUR) AS ts
FROM seq
CROSS JOIN lines l
JOIN water_sensors s ON s.line_id = l.id;
