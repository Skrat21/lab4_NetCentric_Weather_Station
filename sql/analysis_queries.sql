-- 1) Battery status distribution per station (expect ~30/40/30 split)
SELECT
  station_id,
  battery_status,
  COUNT(*) AS msg_count,
  ROUND(100.0 * COUNT(*) / SUM(COUNT(*)) OVER (PARTITION BY station_id), 2) AS pct_of_station
FROM weather_readings
GROUP BY station_id, battery_status
ORDER BY station_id, battery_status;

-- 2) Dropped messages per station (expected vs received, expect ~10% drop rate)
SELECT
  station_id,
  MAX(sequence_number)              AS expected_messages,
  COUNT(*)                          AS received_messages,
  MAX(sequence_number) - COUNT(*)   AS dropped_messages,
  ROUND(100.0 * (MAX(sequence_number) - COUNT(*)) / MAX(sequence_number), 2) AS drop_pct
FROM weather_readings
GROUP BY station_id
ORDER BY station_id;