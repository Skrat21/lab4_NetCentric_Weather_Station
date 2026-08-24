#!/usr/bin/env bash
set -euo pipefail

docker compose -f docker-compose.stations.yml --env-file .env.stations up -d --build