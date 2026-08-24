# Cloud Deployment

1. On the Central Codespace: `cd lab4-weather-monitoring && bash cloud/central-session-init.sh`
2. On the Central Codespace: `bash cloud/run-central.sh`
3. Wait ~30s for Kafka to become ready.
4. On the Stations Codespace: `cd lab4-weather-monitoring && bash cloud/stations-session-init.sh`
5. On the Stations Codespace: `bash cloud/run-stations.sh`
6. On either machine: `bash cloud/verify.sh` to confirm readings are flowing and landing in Neon.