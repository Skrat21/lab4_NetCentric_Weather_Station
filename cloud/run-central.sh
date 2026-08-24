#!/usr/bin/env bash
set -euo pipefail

docker compose -f docker-compose.central.yml --env-file .env.central up -d --build
exec docker compose -f docker-compose.central.yml --env-file .env.central logs -f central-station