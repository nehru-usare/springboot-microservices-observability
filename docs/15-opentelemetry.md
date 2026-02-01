# 15 - OpenTelemetry (OTel)

## The War of Standards
History:
*   Metrics: Prometheus is standard.
*   Tracing: Zipkin, Jaeger, Skywalking... all different formats.
*   Logs: Fluend, Logstash...

**OpenTelemetry** unites them all. It is a **Vendor-Neutral** standard for creating and collecting telemetry data.

## OTel in Spring Boot 3
We do NOT use the "OpenTelemetry Java Agent" (cleaner, but heavier).
We use **Micrometer Tracing Bridge**.
`Micrometer API` -> `Bridge` -> `OpenTelemetry API` -> `OTLP Exporter` -> `Tempo`.

## Why is this better?
If you decide to switch from Tempo to Datadog/NewRelic later:
1.  Change `application.yml` URL.
2.  Or change the `otel-collector-config.yaml`.
3.  **Zero Code Changes** in your Java app.

## The OTel Collector
In our `docker-compose`, we included an `otel-collector`.
It acts as a proxy.
`Apps` -> `Collector` -> `Tempo`.
This allows buffering, retrying, and processing data before storage.


---
-> [Next: 16 - Correlation](./16-correlation-metrics-logs-traces.md)
