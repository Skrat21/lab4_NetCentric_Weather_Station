#!/usr/bin/env bash
set -euo pipefail

# Start tailscaled in userspace-networking mode (Codespaces has no /dev/net/tun)
sudo tailscaled --tun=userspace-networking \
  --state=/var/lib/tailscale/tailscaled.state \
  --socket=/var/run/tailscale/tailscaled.sock &

sleep 2
sudo tailscale up --accept-routes

# Fix Kafka's self-connect: give the kernel a loopback route for this
# machine's own advertised Tailscale IP (userspace-networking mode has
# no tailscale0 interface, so a local process can't dial out to its own
# Tailscale IP without this).
TAILSCALE_IP=$(tailscale ip -4)
sudo ip addr add "${TAILSCALE_IP}/32" dev lo 2>/dev/null || true

echo "Central session ready. Tailscale IP: ${TAILSCALE_IP}"
echo "Confirm this matches KAFKA_ADVERTISED_HOST in .env.central before proceeding."