# AGENT PATCH — Replace Bitnami Kafka/Zookeeper with Official apache/kafka (KRaft mode)

Context: `bitnami/kafka:latest` and `bitnami/zookeeper:latest` no longer exist as free pulls (Bitnami moved all free images behind a paid "Bitnami Secure Images" subscription in August 2025). Fix this by replacing both services in `docker-compose.central.yml` with a single `apache/kafka` service running in KRaft **combined mode** (broker + controller in one process, no Zookeeper needed at all). This is the official, actively-maintained, free image from the Apache Kafka project.

Apply exactly this change. Do not ask questions, do not redesign anything else.

## 1. In `docker-compose.central.yml`

- Delete the entire `zookeeper` service block.
- Replace the `kafka` service block with:

```yaml
  kafka:
    image: apache/kafka:latest
    network_mode: host
    restart: unless-stopped
    environment:
      KAFKA_NODE_ID: 1
      KAFKA_PROCESS_ROLES: broker,controller
      KAFKA_LISTENERS: PLAINTEXT://:9092,CONTROLLER://:9093
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://${KAFKA_ADVERTISED_HOST}:9092
      KAFKA_CONTROLLER_LISTENER_NAMES: CONTROLLER
      KAFKA_LISTENER_SECURITY_PROTOCOL_MAP: CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT
      KAFKA_CONTROLLER_QUORUM_VOTERS: 1@localhost:9093
      KAFKA_INTER_BROKER_LISTENER_NAME: PLAINTEXT
      KAFKA_AUTO_CREATE_TOPICS_ENABLE: "true"
```

- In the `central-station` service block, remove `depends_on: [zookeeper]` if present, and change `depends_on: [kafka]` to a healthcheck-based wait if a `healthcheck` isn't already defined on `kafka` — otherwise keep the existing retry/backoff logic from `CentralStationApp`/`DbMigrator` (Kafka in KRaft mode still takes a few seconds to finish its initial log formatting on first boot).

## 2. Everything else stays identical

- `KAFKA_ADVERTISED_HOST=100.103.226.26` in `.env.central` is unchanged and still drives `KAFKA_ADVERTISED_LISTENERS` above.
- `docker-compose.stations.yml`, `.env.stations`, the Dockerfiles, the Java source, `DbMigrator`, the raining-alert Streams topology, and `sql/analysis_queries.sql` all stay exactly as they are — none of them talk to Zookeeper directly, they only know about the Kafka bootstrap address, so nothing downstream needs to change.
- Update `README-cloud.md`'s service list to remove the Zookeeper line and note "Kafka runs in KRaft mode (no Zookeeper)".

## 3. Re-verify

Run:
```bash
docker compose -f docker-compose.central.yml --env-file .env.central up -d --build
docker ps
```
Confirm only two containers now start on Central (`kafka`, `central-station` — no zookeeper), both reach `Up`, and central-station's logs show a successful Kafka connection within ~15 seconds of Kafka starting. Then re-run `cloud/verify.sh` to confirm readings still flow end-to-end into Neon.
