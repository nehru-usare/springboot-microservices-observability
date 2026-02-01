# 02 - System Architecture

## 🏗 The Big Picture

We are building a simulated **E-Commerce Platform** consisting of 5 microservices.

```mermaid
graph TD
    Client[Client / Postman] -->|HTTP POST /orders| Gateway[API Gateway :8080]
    
    subgraph "Docker Network (microservices-net)"
        Gateway -->|Route| Order[Order Service :8082]
        
        Order -->|HTTP GET /users/{id}| User[User Service :8081]
        Order -->|HTTP POST /payments| Payment[Payment Service :8083]
        Order -->|HTTP POST /notifications| Notification[Notification Service :8084]
        
        User -.->|Logs| Loki
        Order -.->|Logs| Loki
        Payment -.->|Logs| Loki
        Notification -.->|Logs| Loki
        Gateway -.->|Logs| Loki
        
        User -.->|Traces| Tempo
        Order -.->|Traces| Tempo
        Payment -.->|Traces| Tempo
        Notification -.->|Traces| Tempo
        Gateway -.->|Traces| Tempo
        
        User -.->|Metrics| Prom[Prometheus]
        Order -.->|Metrics| Prom
        Payment -.->|Metrics| Prom
        Notification -.->|Metrics| Prom
        Gateway -.->|Metrics| Prom
    end
    
    Prom --> Grafana
    Loki --> Grafana
    Tempo --> Grafana
```

## 🧩 Microservices

| Service | Port | Description | Simulates |
| :--- | :--- | :--- | :--- |
| **API Gateway** | `8080` | Entry point. Routes requests to internal services. | Edge authentication, routing. |
| **Order Service** | `8082` | Core logic. Orchestrates flow. | Business logic, distributed transactions (Saga pattern simplified). |
| **User Service** | `8081` | Manages user profiles. | **High Latency** (Random sleeps). |
| **Payment Service** | `8083` | Processes transactions. | **Random Failures** (10% error rate). |
| **Notification Service** | `8084` | Sends emails/SMS. | **Fire-and-forget** async processing. |

## 👁 Observability Stack (LGTM)

This is the famous **LGTM** stack (Loki, Grafana, Tempo, Mimir/Prometheus).

1.  **Prometheus**: The "Heart". It *pulls* (scrapes) metrics from each service's `/actuator/prometheus` endpoint every 5 seconds.
2.  **Loki**: The "Journal". Services *push* logs to Loki using the `loki-logback-appender`. No sidecars needed for this demo!
3.  **Tempo**: The "Map". Services use OpenTelemetry to *push* trace data (spans) to Tempo.
4.  **Grafana**: The "Eyes". Connects to all the above to visualize the data.

## 🔄 Data Flow (The "Request Lifecycle")

1.  **Request**: You send `POST /api/orders`.
2.  **Trace Start**: API Gateway receives it. `micrometer-tracing` generates a `traceId` (e.g., `65a1...`).
3.  **Propagation**: Gateway calls Order Service. The `traceId` is passed in the HTTP Header `traceparent`.
4.  **Span Creation**: Order Service resumes the trace, creates a new `spanId` (child of Gateway's span).
5.  **Logging**: Order Service logs "Processing order...". The `traceId` is automatically injected into the log MDC (Mapped Diagnostic Context).
6.  **Completion**: Response returns to user.
7.  **Async Export**:
    -   Metrics (counts, timers) stay in memory until Prometheus comes to scrape them.
    -   Logs are batched and sent to Loki HTTP API.
    -   Traces are batched and sent to Tempo gRPC API.


---
-> [Next: 03 - Microservices Basics](./03-springboot-microservices-basics.md)
