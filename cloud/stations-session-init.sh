#!/usr/bin/env bash
set -euo pipefail

# Start tailscaled in userspace-networking mode (Codespaces has no /dev/net/tun)
sudo tailscaled --tun=userspace-networking \
  --state=/var/lib/tailscale/tailscaled.state \
  --socket=/var/run/tailscale/tailscaled.sock &

sleep 2
sudo tailscale up --accept-routes

echo "Stations session ready. Tailscale IP: $(tailscale ip -4)"