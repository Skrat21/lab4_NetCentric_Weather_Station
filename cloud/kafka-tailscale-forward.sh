#!/usr/bin/env bash
set -euo pipefail

# Forward local Kafka traffic through Tailscale userspace networking.
socat TCP-LISTEN:19092,fork,reuseaddr,bind=0.0.0.0 \
  EXEC:'tailscale nc 100.103.226.26 9092' &
echo "Kafka forwarder started on 0.0.0.0:19092 -> 100.103.226.26:9092 (PID $!)"
