# AGENT SCOPING RULE — Read Before Making Any Change

This repo is shared between two GitHub Codespaces working on the same clone: **Central** (Tailscale IP 100.103.226.26) and **Stations** (Tailscale IP 100.98.87.20). You are running on ONE of these two machines. Before doing anything, confirm with the user which machine you are on if it isn't already obvious from context, and then follow the ownership rules below. Do not regenerate, rewrite, or "helpfully improve" any file outside your machine's ownership — the other machine's agent already has (or will have) working code for its half, and independent regeneration causes the two Codespaces to diverge and break each other's fixes.

## File ownership

**Central machine owns (only Central's agent may edit these):**
- `docker-compose.central.yml`
- `central-station/**` (Dockerfile, Java source, pom.xml)
- `cloud/run-central.sh`, `cloud/central-session-init.sh`, `cloud/verify.sh`
- `.env.central` (git-ignored, local only, never committed)
- `sql/**`

**Stations machine owns (only Stations' agent may edit these):**
- `docker-compose.stations.yml`
- `weather-station/**` (Dockerfile, Java source, pom.xml)
- `cloud/run-stations.sh`, `cloud/stations-session-init.sh`
- `.env.stations` (git-ignored, local only, never committed)

**Shared / neither machine's agent edits unilaterally:**
- `common/**` (shared POJOs used by both modules)
- `README-cloud.md`
- `.gitignore`
- root `pom.xml`
- `k8s/**` (Phase 1, not part of this bonus work at all — never touch)

If a task genuinely requires a change to a shared file, stop and say so explicitly to the user instead of making the edit — the user will coordinate that change on one machine, push it, and have the other machine pull it via `git fetch && git reset --hard origin/main` (or a plain merge if there's other local work worth keeping). Never resolve a shared-file conflict by regenerating the whole file from your own understanding of the spec.

## Before starting any task, always run first

```bash
git status
git log --oneline -5
```

If `git status` shows unexpected local changes to files outside your ownership list, stop and flag it to the user rather than proceeding — that's a sign the other machine's agent already made changes here that shouldn't be touched or overwritten.
