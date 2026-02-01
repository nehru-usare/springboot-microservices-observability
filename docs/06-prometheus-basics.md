# 06 - Prometheus Basics

## What is Prometheus?
Prometheus is a time-series database. It is designed to be highly reliable and fast for numeric data.

## Initial Concept: The Scrape Model
Prometheus is **Pull-based**.
-   You don't send data to Prometheus.
-   Prometheus comes to you (via `prometheus.yml` config).
-   It visits `http://api-gateway:8080/actuator/prometheus` and "scrapes" the text.

## Data Model
Every piece of data is a time-series identified by:
1.  **Metric Name**: `http_server_requests_seconds_count`
2.  **Labels (Key-Value pairs)**: `{method="POST", uri="/orders", status="200"}`
3.  **Timestamp & Value**

## Basic PromQL (Prometheus Query Language)

Go to `http://localhost:9090` and try these:

| Query | Meaning |
| :--- | :--- |
| `up` | Is the service reachable? (1 = yes, 0 = no) |
| `process_cpu_usage` | Current CPU usage (0.0 to 1.0) |
| `jvm_memory_used_bytes` | Heap memory used |
| `http_server_requests_seconds_count` | Total requests served (Counter) |

### The Problem with Counters
Counters always go up. A graph of a counter is just a line going to the moon.
We rarely care about "Total requests since startup".
We care about "**Requests per Second (RPS)** right now".

### The `rate()` Function
The most used function in PromQL.
```promql
rate(http_server_requests_seconds_count[1m])
```
*   "Take the counter values from the last 1 minute."
*   "Calculate how fast they are increasing per second."

**Example**:
If count was 100 at T=0, and 160 at T=60s.
Increase = 60. Time = 60s.
Rate = 1 request/second.


---
-> [Next: 07 - Prometheus Advanced](./07-prometheus-advanced.md)
