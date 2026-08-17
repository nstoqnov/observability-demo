# Observability Demo

A **Kotlin + Spring Boot** payments service instrumented with **Micrometer → Prometheus** and
visualized in **Grafana** — business metrics (throughput, success rate, latency percentiles),
not just logs. `docker compose up` brings up the app, Prometheus, Grafana, and a load generator.

![Grafana dashboard](docs/dashboard.png)

## What it demonstrates

- **Custom business metrics** with Micrometer — a `payments.processed{status}` counter (throughput +
  success/decline split) and a `payments.duration` timer with a **histogram** (enables p95 via
  `histogram_quantile`).
- **Prometheus** scraping the app's `/actuator/prometheus` endpoint.
- **Grafana as code** — the datasource and a four-panel dashboard (throughput, outcome split, success
  rate, p95 latency) are provisioned from files, so the dashboard exists the moment the stack starts.
- A **load generator** producing steady traffic, so the dashboard shows live data out of the box.
- The whole stack — app + Prometheus + Grafana — in one `docker compose up`.

## Run it

```bash
docker compose up --build
```
- App → http://localhost:8080  (`POST /api/payments`, `/actuator/prometheus`)
- Prometheus → http://localhost:9090
- Grafana → http://localhost:3000  → **Payments Overview** dashboard (anonymous access enabled)

## Metrics exported

| Metric | Type | Use |
|--------|------|-----|
| `payments_processed_total{status}` | counter | throughput, success-vs-declined |
| `payments_duration_seconds` | timer/histogram | latency, p95/p99 via `histogram_quantile` |

## Why metrics, not just logs

Logs tell you what happened on *one* request; metrics tell you the health of the *system*.
"Is the payment success rate dropping?" or "did p95 latency spike?" is a dashboard query — not a
log grep — and it's what you page on.

## Tests

`MeterRegistry`-level tests verify the instrumentation actually records the counter and timer
(`./gradlew test`).

## Tech stack

Kotlin · Spring Boot · Micrometer · Prometheus · Grafana · Docker Compose.
