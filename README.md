# SpringBoot Microservices Observability (Grafana, Loki, Tempo, Prometheus)

## 🚀 Project Overview
This project is a complete end-to-end course on building verifiable, observable microservices using Spring Boot 3 and the Grafana Stack (LGTM).

**Goal**: Teach "Production-Ready" observability starting from zero.

### 🏗 Architecture
The system simulates an E-Commerce flow:
1.  **API Gateway** (`8080`): Entry point.
2.  **Order Service** (`8082`): Orchestrator. Calls User & Payment.
3.  **User Service** (`8081`): Manages user data (Simulates random high latency).
4.  **Payment Service** (`8083`): Processes payments (Simulates random failures).
5.  **Notification Service** (`8084`): UDP/Async simulation.

### 🛠 Tech Stack
-   **Java 17** (Spring Boot 3.1.x)
-   **Observability**: Prometheus, Grafana, Loki, Tempo.
-   **Tracing**: Micrometer Tracing + OpenTelemetry Bridge.
-   **Infrastructure**: Docker Compose (Multi-stage builds).

---

## ⚡ Quick Start (Hybrid Mode)

We run the **Observability Stack** in Docker, and the **Microservices** locally on your machine.

### 1. Start Infrastructure (Observability)
Run this in the project root:
```bash
docker-compose up -d
```
*Starts Prometheus, Grafana, Loki, Tempo.*

### 2. Start Microservices
You need to run these in separate terminals (or use your IDE like IntelliJ/Eclipse).

```bash
# Terminal 1: API Gateway
cd services/api-gateway && mvn spring-boot:run

# Terminal 2: User Service
cd services/user-service && mvn spring-boot:run

# Terminal 3: Order Service
cd services/order-service && mvn spring-boot:run

# Terminal 4: Payment Service
cd services/payment-service && mvn spring-boot:run

# Terminal 5: Notification Service
cd services/notification-service && mvn spring-boot:run
```

### 3. Verify
*   **Grafana**: [http://localhost:3000](http://localhost:3000)
    *   *Login*: anonymous / anonymous
*   **API Gateway**: `http://localhost:8080/api/orders`
*   **Prometheus**: `http://localhost:9090`

---


## 🧪 End-to-End Verification Guide

### Step 1: Generate Traffic (The "Buy" Action)
We need data to visualize. Run this CURL command (or use Postman) to simulate placement of an order.

**Success Case**:
```bash
curl -X POST http://localhost:8080/api/orders \
     -H "Content-Type: application/json" \
     -d '{"userId": "123", "amount": 100.0}'
```
*Run it 5-10 times.*

> **Tip**: You can also use the included [Postman Collection](postman/observability-collection.json) to generate traffic easily.

**Force Error Case (Payment Fail)**:
Simulate a validation error (negative amount):
```bash
curl -X POST http://localhost:8080/api/orders \
     -H "Content-Type: application/json" \
     -d '{"userId": "123", "amount": -50.0}'
```

---

### Step 2: Using the Observability Tools

#### 📊 Tool 1: Grafana (Visual Dashboards)

**URL**: [http://localhost:3000](http://localhost:3000)

**Step-by-Step:**
1.  **Access Grafana**: Open browser → `http://localhost:3000`
2.  **Login**: No credentials needed (anonymous access enabled)
3.  **Navigate to Dashboard**:
    *   Click **☰ Menu** (top left) → **Dashboards**
    *   Select **"Spring Boot Observability"**
4.  **Analyze Metrics**:
    *   **Request Rate (RPS)**: Top panel shows requests/second across services
    *   **Latency (P95/P99)**: Middle panels show response times
    *   **Error Rate**: Red spikes indicate failures
    *   **JVM Metrics**: Memory usage, GC pauses (bottom panels)

**💡 Pro Tip**: Use the **time picker** (top right) to adjust the view window.

---

#### 📈 Tool 2: Prometheus (Raw Query Engine)

**URL**: [http://localhost:9090](http://localhost:9090)

**Step-by-Step:**
1.  **Access Prometheus**: Open `http://localhost:9090`
2.  **Verify Targets**:
    *   Click **Status** → **Targets**
    *   Confirm all 5 services show **UP** (green)
3.  **Run Queries**:
    *   Click **Graph** (top menu)
    *   Try these queries:

```promql
# Average request rate per service
avg(rate(http_server_requests_seconds_count[1m])) by (application)

# P95 latency
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[1m]))

# Error rate
sum(rate(http_server_requests_seconds_count{status=~"5.."}[1m])) by (application)

# JVM memory usage
jvm_memory_used_bytes{application="order-service"}
```

4. **Visualize**: Click **Graph tab** to see time-series charts

---

#### 📜 Tool 3: Loki (Log Aggregation)

**Access via Grafana Explore**

**Step-by-Step:**
1.  **Open Explore**: In Grafana → Click **🧭 Explore** (compass icon, left sidebar)
2.  **Select Loki**: Top dropdown → Choose **"Loki"** datasource
3.  **Run Log Queries**:

```logql
# All logs from order-service
{application="order-service"}

# Only ERROR level logs
{application="order-service"} |= "ERROR"

# Search for specific text
{application="order-service"} |= "Processing order"

# Filter by log level label
{application="order-service", level="INFO"}
```

4.  **Find TraceID**: Look for logs with `traceId=abc123...` format
5.  **Enable Live Tail**: Click **Live** button (top right) for real-time streaming

**💡 Navigation Tip**: Use **Show Context** (right of each log) to see surrounding logs.

---

#### 📍 Tool 4: Tempo (Distributed Tracing)

**Access via Grafana Explore**

**Step-by-Step:**

**Method 1: From Loki Logs (Recommended)**
1.  In **Loki query** results, find a log with `traceId`
2.  Look for the **Tempo** icon/link next to the traceId
3.  Click it → Grafana opens the trace waterfall view

**Method 2: Direct Search**
1.  In **Explore** → Switch datasource to **"Tempo"**
2.  Click **Search** tab
3.  Filter by:
    *   **Service Name**: `order-service`
    *   **Duration**: `> 100ms` (to find slow requests)
4.  Click on any trace to view details

**Understanding the Waterfall:**
*   **Each bar** = one span (service call)
*   **Bar length** = duration
*   **Colors** = different services
*   **Vertical alignment** = happens in parallel
*   **Stacked** = sequential calls

**Example Flow:**
```
api-gateway (10ms)
  └─> order-service (450ms)
        ├─> user-service (200ms) ← Latency spike!
        ├─> payment-service (150ms)
        └─> notification-service (50ms)
```

---

#### 🔗 Tool 5: Correlation (The "Holy Grail")

**Linking Metrics → Logs → Traces**

1.  **Start with Metrics** (Grafana Dashboard):
    *   Notice a latency spike at `14:32:15`
2.  **Jump to Logs** (Click timestamp → **Explore Logs**):
    *   Query: `{application="order-service"}` with time range around spike
    *   Find error: `"Payment timeout"`
3.  **Get TraceID** from log line: `traceId=7f8e9a2b...`
4.  **View Full Trace** (Click Tempo button):
    *   See exact service call that failed
    *   Duration: `payment-service` took 5s (timeout threshold)

**This flow lets you debug production issues in seconds!** 🚀

---

## 📚 Course Curriculum (Documentation)
This project comes with a complete structured learning path located in the `docs/` folder.

### Part 1: Foundations
*   [00-reading-guide.md](docs/00-reading-guide.md) - **Start Here**
*   [01-observability-introduction.md](docs/01-observability-introduction.md) - Metrics, Logs, Traces explained.
*   [02-system-architecture.md](docs/02-system-architecture.md) - How this project is built.
*   [03-springboot-microservices-basics.md](docs/03-springboot-microservices-basics.md) - Key dependencies.
*   [04-spring-boot-actuator.md](docs/04-spring-boot-actuator.md) - Exploring Endpoints.
*   [05-micrometer-metrics.md](docs/05-micrometer-metrics.md) - Counters, Gauges, Timers.
*   [06-prometheus-basics.md](docs/06-prometheus-basics.md) - PromQL and Rate.

### Part 2: Visualization & Alerting
*   [07-prometheus-advanced.md](docs/07-prometheus-advanced.md) - Histograms & P99 Latency.
*   [08-grafana-basics.md](docs/08-grafana-basics.md) - Panels & Variables.
*   [09-grafana-dashboards.md](docs/09-grafana-dashboards.md) - RED Method / USE Method.
*   [10-grafana-alerting.md](docs/10-grafana-alerting.md) - Avoiding Alert Fatigue.

### Part 3: Logs & Traces
*   [11-logging-introduction.md](docs/11-logging-introduction.md) - Structured Logging.
*   [12-loki-logging.md](docs/12-loki-logging.md) - LogQL & Aggregation.
*   [13-distributed-tracing.md](docs/13-distributed-tracing.md) - Spans & Trace Context.
*   [14-tempo-tracing.md](docs/14-tempo-tracing.md) - Waterfall Views.
*   [15-opentelemetry.md](docs/15-opentelemetry.md) - OTLP Standard.

### Part 4: Production Mastery
*   [16-correlation-metrics-logs-traces.md](docs/16-correlation-metrics-logs-traces.md) - **The Holy Grail**.
*   [17-performance-monitoring.md](docs/17-performance-monitoring.md) - JVM & System Metrics.
*   [18-failure-simulation.md](docs/18-failure-simulation.md) - Chaos Engineering.
*   [19-production-observability.md](docs/19-production-observability.md) - Retention & Sampling.
*   [20-real-world-debugging.md](docs/20-real-world-debugging.md) - Scenario-based learning.
*   [21-final-end-to-end-flow.md](docs/21-final-end-to-end-flow.md) - Graduation Day.

Happy Learning! 🚀
