# AGENT INSTRUCTION — Lab 4 Bonus: Cloud Deployment (No Kubernetes)

You are an autonomous coding agent continuing work on the existing `lab4-weather-monitoring` Maven project (already built and verified in Phase 1: 10 weather stations, Kafka, a raining-alert Kafka Streams processor, and a central station doing batch inserts into Postgres — all previously validated locally/on Kubernetes). Your job now is **only** to add the cloud (bonus) deployment path described below. Do not redesign anything from Phase 1. Do not touch the Kubernetes manifests in `k8s/` — they stay as-is. Do not ask the user any design questions — every decision is fixed below. Do not produce the written report; only produce runnable artifacts (compose files, scripts, env files, Dockerfiles reused as-is).

## 0. Infrastructure that is ALREADY provisioned (do not attempt to create these — just target them)

| Role | Value |
|---|---|
| Central machine (hosts Kafka + Zookeeper + central-station app) | a GitHub Codespace, reachable at Tailscale IP **100.103.226.26** |
| Weather Stations machine | a separate GitHub Codespace, reachable at Tailscale IP **100.98.87.20** |
| Private network between the two machines | Tailscale (already `tailscale up`'d and connected on both; treat `100.103.226.26` and `100.98.87.20` as ordinary routable IPs — no VPN-specific code needed, they behave like LAN IPs) |
| Managed SQL database | Neon (managed Postgres), connection string: `postgresql://neondb_owner:npg_Iz7JTjYNic5k@ep-restless-lake-b1yu0m9n-pooler.c-5.eu-central-1.aws.neon.tech/neondb?sslmode=require&channel_binding=require` — publicly reachable over the internet already, no Tailscale needed for this hop |
| Kubernetes | **not used** for this bonus path — plain Docker / Docker Compose only, per lab spec section 6.A |

Both Codespaces already have Docker available (Codespaces ship with Docker-in-Docker). Do not write Terraform/Ansible/cloud-provisioning code — the VMs already exist.

## 1. Fixed decisions for this phase

- Weather stations and the central base station **must not run on the same machine** — enforced simply by the fact that they're two separate Codespaces.
- Kafka + Zookeeper run **only** on the Central machine.
- All 10 weather-station processes run **only** on the Stations machine, each as its own Docker container (not Kubernetes pods this time — 10 containers via `docker compose` with `deploy.replicas` is not usable outside swarm, so instead define **10 explicit services** `weather-station-1` … `weather-station-10` in one compose file, each with `STATION_ID` env `1`..`10`).
- **Networking mode**: on the Central machine, run Kafka, Zookeeper, and the central-station app with `network_mode: host` in Docker Compose (not the default bridge network). This is required so Kafka's advertised listener can be the host's Tailscale IP and be reached consistently both by the remote Stations machine and by the local central-station app without NAT hairpin issues.
- Kafka `KAFKA_CFG_ADVERTISED_LISTENERS` / `advertised.listeners` = `PLAINTEXT://100.103.226.26:9092`. Zookeeper connect = `localhost:2181` (same host, host networking).
- On the Stations machine, the 10 weather-station containers do **not** need host networking (they're only outbound clients); regular bridge networking is fine. Each sets `KAFKA_BOOTSTRAP_SERVERS=100.103.226.26:9092`.
- Central-station app's DB connection uses the Neon connection string above, injected via an env var `DATABASE_URL`, **never hardcoded in source** — read it from the environment exactly like the Kubernetes Secret was read in Phase 1 (reuse the same `DbConfig` class/env-var name if Phase 1 already used one called `DATABASE_URL`; if Phase 1 used separate `DB_HOST`/`DB_PORT`/`DB_USER`/`DB_PASSWORD`/`DB_NAME` vars instead, parse the Neon URL into those same four/five env vars in the compose file rather than changing the Java code).
- Reuse the exact same Dockerfiles built in Phase 1 (`weather-station/Dockerfile`, `central-station/Dockerfile`) unchanged — do not rewrite them, just reference the built images.
- No Kubernetes Secrets this time — put credentials in a `.env` file at the repo root that is **git-ignored** (create/append to `.gitignore` to exclude it), and reference it from the compose files via `env_file:`. Never inline the Neon password directly into a committed YAML file.

## 2. Files to create

```
lab4-weather-monitoring/
├── .env.central                        (git-ignored; DATABASE_URL=<neon string>, plus KAFKA_ADVERTISED_HOST=100.103.226.26)
├── .env.stations                       (git-ignored; KAFKA_BOOTSTRAP_SERVERS=100.103.226.26:9092)
├── .gitignore                          (append: .env.central, .env.stations)
├── docker-compose.central.yml          (zookeeper, kafka, central-station — all network_mode: host)
├── docker-compose.stations.yml         (weather-station-1 .. weather-station-10, bridge network, env STATION_ID + bootstrap server)
└── cloud/
    ├── run-central.sh                  (helper: `docker compose -f docker-compose.central.yml --env-file .env.central up -d --build`, then tails central-station logs)
    ├── run-stations.sh                 (helper: `docker compose -f docker-compose.stations.yml --env-file .env.stations up -d --build`)
    └── verify.sh                       (helper: runs `docker exec` into the kafka container to console-consume `weather-readings` for 10s, and prints a `SELECT COUNT(*) FROM weather_readings;` against Neon via `psql "$DATABASE_URL"` if `psql` is available, else via a one-off `docker run --rm postgres:16-alpine psql "$DATABASE_URL" -c "..."`)
```

## 3. `docker-compose.central.yml` — required services

1. **zookeeper**: `bitnami/zookeeper:latest`, `network_mode: host`, env `ALLOW_ANONYMOUS_LOGIN=yes`, `ZOOKEEPER_CLIENT_PORT=2181` (Zookeeper will bind to the host's `2181` — fine since nothing else is using it on this Codespace).
2. **kafka**: `bitnami/kafka:latest`, `network_mode: host`, `depends_on: [zookeeper]`, env: `KAFKA_CFG_ZOOKEEPER_CONNECT=localhost:2181`, `ALLOW_PLAINTEXT_LISTENER=yes`, `KAFKA_CFG_LISTENERS=PLAINTEXT://0.0.0.0:9092`, `KAFKA_CFG_ADVERTISED_LISTENERS=PLAINTEXT://${KAFKA_ADVERTISED_HOST}:9092`.
3. **central-station**: build from `central-station/Dockerfile`, `network_mode: host`, `depends_on: [kafka]`, env: `KAFKA_BOOTSTRAP_SERVERS=localhost:9092` (same host, so localhost works here even though remote stations use the Tailscale IP), `DATABASE_URL` from `.env.central`. Add a `restart: unless-stopped` and a startup delay/retry loop (Kafka takes a few seconds to be ready) — either a `healthcheck` on the kafka service that central-station's `depends_on` waits on (`condition: service_healthy`), or a simple retry loop already present in `DbMigrator`/`CentralStationApp` from Phase 1 (reuse if it exists; add a basic Kafka-connect retry with backoff if it doesn't).

## 4. `docker-compose.stations.yml` — required services

Ten services named `weather-station-1` through `weather-station-10`, each: build from `weather-station/Dockerfile`, plain bridge network (default), env `STATION_ID=<1..10>` and `KAFKA_BOOTSTRAP_SERVERS=${KAFKA_BOOTSTRAP_SERVERS}` (from `.env.stations`), `restart: unless-stopped`.

## 5. Central-station DB startup behavior

On boot, central-station must run the same `CREATE TABLE IF NOT EXISTS weather_readings (...)` migration from Phase 1 against the Neon database before consuming from Kafka — reuse the Phase 1 `DbMigrator` unchanged, it just now points at Neon via `DATABASE_URL` instead of the in-cluster Postgres service.

## 6. Execution order (document this exactly in `README-cloud.md`, plain command list, no prose essay)

1. On the **Central** Codespace: `cd lab4-weather-monitoring && bash cloud/run-central.sh`
2. Wait ~30s for Kafka to become ready.
3. On the **Stations** Codespace: `cd lab4-weather-monitoring && bash cloud/run-stations.sh`
4. On either machine: `bash cloud/verify.sh` to confirm readings are flowing and landing in Neon.

## 7. Definition of done

1. `docker compose -f docker-compose.central.yml --env-file .env.central up -d --build` succeeds on the Central Codespace; `docker ps` shows zookeeper, kafka, central-station all `Up`.
2. `docker compose -f docker-compose.stations.yml --env-file .env.stations up -d --build` succeeds on the Stations Codespace; `docker ps` shows all 10 `weather-station-N` containers `Up`.
3. Central-station logs show successful Kafka consumption and periodic batch-insert flush lines (reuse Phase 1's logging).
4. Querying Neon (via `cloud/verify.sh` or the Neon SQL editor in the browser) with the same two queries from `sql/analysis_queries.sql` (Phase 1) returns populated rows for all 10 stations with battery split ~30/40/30 and drop rate ~10%, exactly like the Kubernetes run.
5. `raining-alerts` topic on the Central Kafka receives messages when humidity > 70 — verify with `docker exec -it <kafka_container> kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic raining-alerts --from-beginning`.
6. No secret values (Neon password, etc.) appear in any file that isn't listed in `.gitignore`.

Do not create AWS/Azure/GCP-specific IaC, do not attempt to provision new VMs, and do not write the final report — only the compose files, env templates, helper scripts, and the short `README-cloud.md` command list. Begin by creating `.gitignore` updates and the two `.env.*` templates (with placeholder comments showing where the real values in section 0 must be pasted in by the user, since the actual `.env.central`/`.env.stations` files themselves are git-ignored and must be created locally, not committed).
