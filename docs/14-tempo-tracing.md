# 14 - Tempo Tracing

## What is Tempo?
Grafana Tempo is a high-volume distributed tracing backend.
*   It is designed to store 100% of traces (no sampling needed in many cases).
*   It works perfectly with S3/MinIO object storage (cheap!).

## Visualizing in Grafana
Tempo provides the "Waterfall View".
*   A Gantt chart of your request.
*   **Length of bar** = Time taken.
*   **Color** = Service name.
*   **Gap between bars** = Network latency or processing gaps.

## Finding Traces
You rarely search for a specific Trace ID manually. You find them via **Exemplars** (correlation).
1.  You see a "Latency Spike" in a metrics graph.
2.  You see little "dots" (Exemplars) on the graph.
3.  Click a dot -> "Show me the Trace for this specific slow request".
4.  Tempo opens showing exactly why it was slow (e.g., "DB query took 5s").

## Tempo Config
In our `docker-compose.yml`, we expose port `4317` (OTLP gRPC).
Our apps send traces to `http://tempo:4318/v1/traces` (HTTP) or `http://tempo:4317` (gRPC).


---
-> [Next: 15 - OpenTelemetry](./15-opentelemetry.md)
