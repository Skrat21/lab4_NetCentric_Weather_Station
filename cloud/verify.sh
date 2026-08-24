#!/usr/bin/env bash
set -euo pipefail

if [[ -f .env.central ]]; then
  set -a
  # shellcheck disable=SC1091
  source .env.central
  set +a
fi

if [[ -z "${DATABASE_URL:-}" ]]; then
  echo "DATABASE_URL is required; run this from the central workspace or export it." >&2
  exit 1
fi

kafka_container="$(docker ps --filter name=kafka --format '{{.Names}}' | head -n 1)"
if [[ -n "$kafka_container" ]]; then
  echo "Consuming weather-readings for 10 seconds from $kafka_container:"
  timeout 10s docker exec "$kafka_container" kafka-console-consumer.sh \
    --bootstrap-server localhost:9092 --topic weather-readings --from-beginning || true
else
  echo "No local Kafka container found; skipping console consumption."
fi

echo "Neon weather_readings count:"
if command -v psql >/dev/null 2>&1; then
  psql "$DATABASE_URL" -c 'SELECT COUNT(*) FROM weather_readings;'
else
  docker run --rm postgres:16-alpine psql "$DATABASE_URL" -c 'SELECT COUNT(*) FROM weather_readings;'
fi