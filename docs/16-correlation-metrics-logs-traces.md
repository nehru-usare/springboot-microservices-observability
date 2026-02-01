# 16 - Correlation (The Holy Grail)

## The Disconnected Data Problem
*   **Metrics** say "Error rate is high". (But WHICH requests?)
*   **Logs** say "NullPointerException". (But which USER caused it?)
*   **Traces** say "DB call slow". (But what ERROR did it cause?)

**Correlation** links these three pillars.

## 1. Trace ID in Logs
We configured `logback` to include `%X{traceId}`.
When a request comes in:
1.  Micrometer puts `traceId` in MDC (Thread Local storage).
2.  Logback reads MDC and prints `traceId` in JSON.
3.  Loki reads JSON.
4.  **Result**: In Grafana Loki Panel, you see a "Tempo" button next to every log line. Click it -> Jump to Trace.

## 2. Exemplars (Metrics to Traces)
Prometheus supports "Exemplars".
When `http_server_requests_seconds_bucket` increments, it can attach a **Trace ID** to that specific event.
*   **Result**: In Grafana Heatmap/Graph, you see "dots". Hover -> "Trace ID: 123" -> Click -> Jump to Trace.
*   We need `-Dspring.cloud.openfeign.micrometer.enabled=true` (or generic Micrometer) + `--enable-feature=exemplar-storage` in Prometheus.

## 3. Traces to Logs
In Tempo (Waterfall view), you can click a generic "Logs for this Span" button.
*   It automatically queries Loki for `{traceId="xyz"}`.
*   **Result**: You see exactly the logs for that specific 200ms span, side-by-side.


---
-> [Next: 17 - Performance Monitoring](./17-performance-monitoring.md)
