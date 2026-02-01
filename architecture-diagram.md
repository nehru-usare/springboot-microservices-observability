# System Architecture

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

## Data Flow
1.  **Client** sends request to **Gateway**.
2.  **Gateway** propagates `traceparent` header to **Order Service**.
3.  **Order Service** creates a new Span, calls **User Service**.
4.  **User Service** adds simulated latency, returns response.
5.  **Order Service** calls **Payment Service**.
6.  **Payment Service** may fail (random simulation).
7.  **Order Service** calls **Notification Service** asynchronously.
8.  **All Services** push Logs to Loki (with traceId), Metrics to Prometheus Endpoint, and Traces to Tempo (OTLP).
