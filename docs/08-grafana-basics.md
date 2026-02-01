# 08 - Grafana Basics

## What is Grafana?
Grafana is the "Front-end" for your observability. It doesn't store data itself; it queries Datasources (Prometheus, Loki, Tempo).

## Core Concepts

### 1. Datasource
A connection to a database.
*   **Prometheus**: For Graphs.
*   **Loki**: For Logging Console.
*   **Tempo**: For Trace Waterfall.

### 2. Panel
The basic visualization block.
*   **Time Series**: Standard line chart.
*   **Stat**: Big number (e.g., "99.9% Uptime").
*   **Gauge**: Speedometer style.
*   **Bar Gauge**: Horizontal bars (good for comparing services).

### 3. Dashboard
A collection of panels. Dashboards can be:
*   **Static**: Hardcoded values.
*   **Dynamic**: Using Variables.

## Variables (Templating)
Instead of hardcoding `application="user-service"`, we use variables.
1.  Go to Dashboard Settings -> Variables.
2.  Create variable `$service`.
3.  Query: `label_values(up, application)`.
4.  Result: A dropdown list of all services in your Prometheus!

**Usage in Panel**:
```promql
rate(http_server_requests_seconds_count{application="$service"}[1m])
```
Now one dashboard works for ALL metrics!


---
-> [Next: 09 - Grafana Dashboards](./09-grafana-dashboards.md)
