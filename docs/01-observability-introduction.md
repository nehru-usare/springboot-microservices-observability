# 01 - Observability Introduction

## What is Observability?
Observability is the ability to understand the internal state of a system based on its external outputs. In software, these outputs are **Telemetry Data**:
1.  **Metrics**: "What is happening?" (Counts, Gauges, Histograms)
2.  **Logs**: "Why is it happening?" (Events, Errors)
3.  **Traces**: "Where is it happening?" (Path of a request)

## The Stack
-   **Spring Boot**: The application framework. Use `micrometer` to instrument code.
-   **Prometheus**: Stores time-series metrics.
-   **Grafana**: Visualizes everything.
-   **Loki**: Stores logs (like Prometheus for logs).
-   **Tempo**: Stores traces (high volume, low cost).

## Concepts
-   **Cardinality**: The number of unique time-series. High cardinality (e.g., userId in tags) can kill Prometheus.
-   **Span**: A unit of work in a trace.
-   **Trace ID**: Unique ID for a whole request flow.
-   **Correlation**: Linking Trace ID in Logs to Traces and Metrics.

## Real World Example
When `order-service` calls `payment-service`:
1.  `order-service` generates `traceId=abc`.
2.  It sends HTTP request with header `traceparent: ...abc...`.
3.  `payment-service` reads header, uses same `traceId`, creates new `spanId`.
4.  If `payment-service` errors, it logs `ERROR ... traceId=abc`.
5.  In Grafana, you see the error log -> click `traceId` -> see the full path!


---
-> [Next: 02 - System Architecture](./02-system-architecture.md)
