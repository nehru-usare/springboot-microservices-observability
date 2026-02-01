# USECASE.md - Tool Roles & Responsibilities

## 🎯 Purpose
This document explains the **exact role** of each tool in this observability project. Think of this as the "Who does what?" guide.

---

## 📊 The LGTM Stack Overview

**LGTM** = **L**oki + **G**rafana + **T**empo + **M**imir/Prometheus

This is the modern, open-source observability stack from Grafana Labs.

---

## 🔧 Application Layer Tools

### 1. **Spring Boot** (Framework)
**Role**: Application framework that runs our microservices.

**What it does**:
- Provides embedded web server (Tomcat)
- Manages dependency injection
- Auto-configures components
- Hosts REST endpoints

**In this project**:
- Runs 5 microservices (Gateway, User, Order, Payment, Notification)
- Version: 3.1.2
- Java Version: 17

**Why we need it**: Without Spring Boot, we'd have to manually configure web servers, routing, DI containers, etc.

---

### 2. **Spring Boot Actuator** (Monitoring Extension)
**Role**: Exposes production-ready management endpoints.

**What it does**:
```
GET /actuator/health          → Health check (UP/DOWN)
GET /actuator/info            → Application metadata
GET /actuator/metrics         → Raw metrics names
GET /actuator/prometheus      → Metrics in Prometheus format
GET /actuator/loggers         → Change log levels at runtime
```

**In this project**:
- Enabled on all 5 services
- Exposes: `health`, `info`, `prometheus`, `metrics`
- URL: `http://localhost:8081/actuator/prometheus` (example)

**Configuration**:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health, info, prometheus, metrics
```

**Why we need it**: This is how Prometheus **scrapes** metrics from your app. Without Actuator, Prometheus has nothing to pull.

---

### 3. **Micrometer** (Metrics Instrumentation Library)
**Role**: Creates and exports metrics from your Java code.

**What it does**:
- **Counters**: Track counts (e.g., total requests)
- **Gauges**: Track current values (e.g., active threads)
- **Timers**: Track durations (e.g., HTTP request latency)
- **Histograms**: Track distributions (e.g., response size buckets)

**In this project**:
- Dependency: `micrometer-registry-prometheus`
- Auto-instruments HTTP requests via Spring Boot
- Tracks: Request count, latency (p50, p95, p99), error counts

**Example Metric**:
```
http_server_requests_seconds_count{method="POST",uri="/orders"} 42
http_server_requests_seconds_sum{method="POST",uri="/orders"} 1.23
```

**Why we need it**: Java apps don't produce metrics natively. Micrometer is the "sensor" that measures everything.

---

### 4. **Micrometer Tracing** (Distributed Tracing Library)
**Role**: Generates and propagates trace IDs across services.

**What it does**:
1. Creates a **Trace** (unique ID for entire request flow)
2. Creates **Spans** (one per service call)
3. Propagates trace context via HTTP headers
4. Injects `traceId` and `spanId` into logs (MDC)

**In this project**:
- Dependency: `micrometer-tracing-bridge-otel`
- Auto-instruments HTTP calls
- Sends traces to Tempo via OpenTelemetry

**Example Flow**:
```
Client → API Gateway [traceId=abc, spanId=1]
         → Order Service [traceId=abc, spanId=2]
           → User Service [traceId=abc, spanId=3]
```

**Why we need it**: Without this, you can't see which service is slow or failing in a distributed call chain.

---

### 5. **OpenTelemetry (OTLP)** (Tracing Standard)
**Role**: Vendor-neutral standard for sending telemetry data.

**What it does**:
- Defines **OTLP protocol** (OpenTelemetry Protocol)
- Exports traces to backends (Tempo, Jaeger, Zipkin)
- Uses gRPC or HTTP for transport

**In this project**:
- Dependency: `opentelemetry-exporter-otlp`
- Sends traces to Tempo at `http://localhost:4318/v1/traces`
- Protocol: HTTP (OTLP/HTTP)

**Configuration**:
```yaml
management:
  otlp:
    tracing:
      endpoint: http://localhost:4318/v1/traces
```

**Why we need it**: Micrometer creates traces, but OpenTelemetry **sends** them to Tempo. It's the delivery mechanism.

---

### 6. **Loki Logback Appender** (Log Shipping)
**Role**: Sends logs from your app to Loki.

**What it does**:
- Intercepts log statements (via Logback)
- Batches log lines
- Sends them to Loki HTTP API
- Adds labels (application name, log level)

**In this project**:
- Dependency: `loki-logback-appender` (version 1.4.1)
- Configured in `logback-spring.xml`
- Sends to: `http://localhost:3100/loki/api/v1/push`

**Example Log**:
```
2026-02-02 01:25:30.123 [http-nio-8080-exec-1] INFO  OrderController [traceId=abc123,spanId=def456] - Processing order
```

**Why we need it**: Without this, logs only go to console. Loki stores them for querying later.

---

## 📊 Observability Stack Tools

### 7. **Prometheus** (Metrics Database)
**Role**: Scrapes, stores, and queries time-series metrics.

**What it does**:
- **Pulls** (scrapes) metrics from `/actuator/prometheus` every 5-15 seconds
- Stores metrics in time-series database
- Provides PromQL query language
- Evaluates alerting rules

**In this project**:
- Docker image: `prom/prometheus:v2.46.0`
- Port: `9090`
- Config: `observability/prometheus/prometheus.yml`
- Targets: All 5 microservices

**Example Query**:
```promql
rate(http_server_requests_seconds_count[1m])
```

**Why we need it**: This is the **brain** for metrics. Without Prometheus, you'd have no historical data to chart.

---

### 8. **Grafana** (Visualization Platform)
**Role**: Visualizes metrics, logs, and traces in dashboards.

**What it does**:
- Connects to data sources (Prometheus, Loki, Tempo)
- Creates dashboards with graphs, tables, heatmaps
- Runs queries via PromQL, LogQL, TraceQL
- Sends alerts to PagerDuty, Slack, email

**In this project**:
- Docker image: `grafana/grafana:10.0.3`
- Port: `3000`
- Login: Anonymous (admin role)
- Data sources: Prometheus, Loki, Tempo

**Example Use**:
- View request rate graph (Prometheus)
- Search logs by traceId (Loki)
- View trace waterfall (Tempo)

**Why we need it**: Prometheus/Loki/Tempo are databases. Grafana is the **eyes** that make data visual and actionable.

---

### 9. **Loki** (Log Aggregation System)
**Role**: Stores and queries logs.

**What it does**:
- Receives logs from apps (via HTTP push)
- Indexes **labels** only (not full text)
- Provides LogQL query language
- Stores logs in chunks (S3, local disk)

**In this project**:
- Docker image: `grafana/loki:2.8.3`
- Port: `3100`
- Config: `observability/loki/loki-config.yaml`
- Storage: Local filesystem (`/tmp/loki`)

**Example Query (LogQL)**:
```
{application="order-service"} |= "ERROR"
```

**Why we need it**: Traditional log files are per-server. Loki **aggregates** logs from all services in one place with powerful queries.

---

### 10. **Tempo** (Distributed Tracing Backend)
**Role**: Stores and queries distributed traces.

**What it does**:
- Receives traces via OTLP (OpenTelemetry Protocol)
- Stores trace data (spans) efficiently
- Provides TraceQL query language
- Links traces to logs (via traceId)

**In this project**:
- Docker image: `grafana/tempo:2.1.1`
- Ports: `3200` (UI), `4318` (OTLP HTTP)
- Config: `observability/tempo/tempo-config.yaml`
- Storage: Local filesystem (`/tmp/tempo`)

**Example Search**:
- Find traces for `order-service` with duration > 500ms
- Click a traceId in Loki → View full trace

**Why we need it**: Logs show "what happened." Traces show "**where the time went**" across multiple services.

---

### 11. **OpenTelemetry Collector** (Optional Aggregator)
**Role**: Receives, processes, and forwards telemetry data.

**What it does**:
- Acts as a middleman between apps and backends
- Can transform data (sampling, filtering)
- Can export to multiple backends simultaneously
- Reduces load on applications

**In this project**:
- Docker image: `otel/opentelemetry-collector:0.80.0`
- Port: `4318` (OTLP HTTP)
- Config: `observability/otel/otel-collector-config.yaml`
- Forwards to: Tempo

**Why we need it (Advanced)**:
- In production, apps shouldn't talk directly to Tempo (single point of failure)
- Collector provides buffering, retries, and sampling
- For this learning project, it's optional but shows best practices

---

## 🌐 Application Infrastructure

### 12. **Spring Cloud Gateway** (API Gateway)
**Role**: Entry point and router for all microservices.

**What it does**:
- Routes requests (e.g., `/api/orders` → `http://localhost:8082/orders`)
- Rewrites paths (strips `/api` prefix)
- Can add authentication, rate limiting, load balancing
- Propagates trace context to downstream services

**In this project**:
- Port: `8080`
- Routes 4 backend services (user, order, payment, notification)
- Configuration: `application.yml` (YAML-based routes)

**Example Route**:
```yaml
- id: order-service
  uri: http://localhost:8082
  predicates:
    - Path=/api/orders/**
  filters:
    - RewritePath=/api/orders(?<segment>.*), /orders${segment}
```

**Why we need it**: Without a gateway, clients would need to know the URL of every microservice. The gateway is the **single entry point**.

---

## 📋 Tool Responsibility Matrix

| Tool | Metrics | Logs | Traces | Visualize | Query | Alert |
|------|---------|------|--------|-----------|-------|-------|
| **Spring Boot Actuator** | ✅ Expose | ❌ | ❌ | ❌ | ❌ | ❌ |
| **Micrometer** | ✅ Create | ❌ | ✅ Create | ❌ | ❌ | ❌ |
| **OpenTelemetry** | ❌ | ❌ | ✅ Send | ❌ | ❌ | ❌ |
| **Loki Appender** | ❌ | ✅ Send | ❌ | ❌ | ❌ | ❌ |
| **Prometheus** | ✅ Store | ❌ | ❌ | ❌ | ✅ PromQL | ✅ Rules |
| **Loki** | ❌ | ✅ Store | ❌ | ❌ | ✅ LogQL | ❌ |
| **Tempo** | ❌ | ❌ | ✅ Store | ❌ | ✅ TraceQL | ❌ |
| **Grafana** | ✅ Chart | ✅ View | ✅ View | ✅ Dashboards | ✅ All | ✅ Via Prometheus |
| **Spring Cloud Gateway** | ❌ | ❌ | ✅ Propagate | ❌ | ❌ | ❌ |
| **OTel Collector** | ❌ | ❌ | ✅ Forward | ❌ | ❌ | ❌ |

---

## 🔄 Data Flow Summary

### Metrics Flow
```
Java App → Micrometer → Actuator Endpoint (/actuator/prometheus)
                                ↓
                          Prometheus (scrapes every 5s)
                                ↓
                            Grafana (queries PromQL)
                                ↓
                          Dashboard Chart
```

### Logs Flow
```
Java App (Logback) → Loki Appender → Loki HTTP API
                                          ↓
                                      Loki Storage
                                          ↓
                                   Grafana (queries LogQL)
                                          ↓
                                      Log Viewer
```

### Traces Flow
```
Java App → Micrometer Tracing → OpenTelemetry Exporter
                                          ↓
                                      OTLP HTTP
                                          ↓
                              OTel Collector (optional)
                                          ↓
                                    Tempo gRPC
                                          ↓
                                   Tempo Storage
                                          ↓
                                Grafana (queries TraceQL)
                                          ↓
                                  Trace Waterfall
```

---

## 🎓 When to Use Each Tool

### Use **Prometheus** when you need to:
- Track request rates (RPS)
- Monitor CPU/memory usage
- Track HTTP status codes (2xx, 4xx, 5xx)
- Create alerts on SLO violations
- Calculate percentiles (p50, p95, p99)

### Use **Loki** when you need to:
- Search logs by text (e.g., "ERROR")
- Filter logs by service or log level
- Find logs with specific traceId
- Debug "what happened" questions
- View structured JSON logs

### Use **Tempo** when you need to:
- Find slow requests (duration > 1s)
- See which service in the chain is slow
- Track cross-service call paths
- Debug "why is this slow" questions
- Visualize request flow

### Use **Grafana** when you need to:
- Create dashboards for ops teams
- Correlate metrics + logs + traces
- Set up alerts with PagerDuty
- Share visualizations with stakeholders
- Drill down from graph → logs → trace

---

## 🔧 Real-World Use Case Example

### Scenario: "Orders are slow!"

**Step 1: Start with Metrics (Prometheus)**
- Open Grafana dashboard
- See "Order Service" latency spike at 14:30
- p95 latency = 3 seconds (normally 200ms)

**Step 2: Jump to Logs (Loki)**
- Query: `{application="order-service"} |= "ERROR"`
- Time range: 14:25 - 14:35
- Find log: `ERROR: Payment Service timeout after 5s`

**Step 3: View Trace (Tempo)**
- Copy traceId from error log: `abc123...`
- Click "Tempo" button in Grafana
- See waterfall:
  - order-service: 5.2s total
    - user-service: 150ms ✅
    - payment-service: 5.0s ❌ (timeout!)

**Step 4: Root Cause**
Payment service is hanging due to database connection pool exhaustion.

**Step 5: Fix**
Increase payment-service connection pool size from 10 to 50.

**Total debug time**: ~2 minutes (vs hours without observability!)

---

## ✅ Summary

| Component | One-Sentence Role |
|-----------|-------------------|
| **Spring Boot** | Runs your microservices |
| **Actuator** | Exposes metrics endpoints |
| **Micrometer** | Creates metrics and traces |
| **OpenTelemetry** | Sends traces to Tempo |
| **Loki Appender** | Sends logs to Loki |
| **Prometheus** | Stores and queries metrics |
| **Loki** | Stores and queries logs |
| **Tempo** | Stores and queries traces |
| **Grafana** | Visualizes everything |
| **Spring Cloud Gateway** | Routes requests and propagates traces |
| **OTel Collector** | Buffers and forwards traces (optional) |

---

**Bottom Line**: Each tool has a **specific job**. Together, they form a complete observability platform that lets you monitor, debug, and improve your microservices.
