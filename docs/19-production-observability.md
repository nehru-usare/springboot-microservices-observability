# 19 - Production Observability Checklist

## 1. Sampling Policy
In Dev, we log/trace 100%. In Prod with 1M RPM, this kills the DB.
*   **Metrics**: Keep 100% (It's aggregated, so cost is constant).
*   **Logs**: Keep 100% of ERROR, maybe 10% of INFO.
*   **Traces**: **Sample Aggressively**.
    *   Keep 1% of success traces.
    *   Keep 100% of ERROR traces (Tail Sampling - requires OTel Collector).

## 2. Retention
*   **Metrics**: 15 days for high precision. 1 year for downsampled (historical trends).
*   **Logs**: 7-30 days (Expensive!).
*   **Traces**: 3-7 days (Very high volume).

## 3. High Availability
*   Running 1 Prometheus? It's a Single Point of Failure.
*   **Production**: Use **Thanos** or **Grafana Mimir**. They cluster Prometheus for HA and long-term storage (S3).

## 4. Security
*   Protect your dashboards!
*   Never expose `/actuator` publicly.
*   Sanitize logs (PII, Credit Cards). Do not log `user.password`!


---
-> [Next: 20 - Real World Debugging](./20-real-world-debugging.md)
