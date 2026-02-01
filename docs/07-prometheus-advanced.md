# 07 - Prometheus Advanced

## Histograms & Latency
Knowing the "Average Latency" is often useless.
*   **Example**: 99 requests take 1ms. 1 request takes 10s.
*   **Average**: ~100ms.
*   **Reality**: 1 user is furious (10s waiting), 99 are happy.
*   **Averages hide outliers.**

## The Solution: P95 and P99
*   **P95 (95th Percentile)**: "95% of requests were faster than this value".
*   **P99 (99th Percentile)**: "99% of requests were faster than this value".

If P99 = 200ms, it means 1 in 100 requests (the slowest ones) are taking at least 200ms.

## Micrometer Histograms
Micrometer sends histogram data as buckets:
*   `http_server_requests_seconds_bucket{le="0.1"}` (Requests <= 100ms)
*   `http_server_requests_seconds_bucket{le="1.0"}` (Requests <= 1s)
*   `http_server_requests_seconds_bucket{le="+Inf"}` (All requests)

## Advanced PromQL: Using `histogram_quantile`
To calculate P95 from buckets:

```promql
histogram_quantile(0.95, sum(rate(http_server_requests_seconds_bucket[5m])) by (le))
```
*   `rate(...)`: Calculate per-second increase.
*   `sum(...) by (le)`: Aggregate across all pods/instances.
*   `histogram_quantile(...)`: Magic math to estimate the P95 value.

## Important Note
For this to work in Spring Boot, you often need to enable percentile histograms in `application.yml`:
```yaml
management:
  metrics:
    distribution:
      percentiles-histogram:
        http.server.requests: true
```
(We enabled this globally or via Micrometer config in our project).


---
-> [Next: 08 - Grafana Basics](./08-grafana-basics.md)
