# 12 - Loki Logging

## What is Loki?
Loki is "Prometheus for Logs".
*   It doesn't index the *content* of the log (like ElasticSearch).
*   It only indexes the **labels** (metadata).
*   This makes it incredibly cheap and fast to operate.

## LogQL (Loki Query Language)
Similar to PromQL.

### 1. Log Selector
Select logs from the specific app:
```logql
{application="order-service"}
```

### 2. Search Text
Filter lines containing "ERROR":
```logql
{application="order-service"} |= "ERROR"
```

### 3. Extract JSON
Turn log line into fields:
```logql
{application="payment-service"} | json
```

### 4. Metrics from Logs!
Calculated error rate from logs (if you didn't have metrics):
```logql
count_over_time({application="payment-service"} |= "ERROR" [1m])
```

## How we integrated it
We used `loki-logback-appender` in `pom.xml`.
*   **Pros**: Simple, logs include TraceID out of the box.
*   **Cons**: Application is coupled to logging backend.
*   **Alternative**: Write to `stdout` (console), and let **Promtail** (a daemon) read the docker logs and send to Loki. Using `stdout` is the 12-Factor App standard.


---
-> [Next: 13 - Distributed Tracing](./13-distributed-tracing.md)
