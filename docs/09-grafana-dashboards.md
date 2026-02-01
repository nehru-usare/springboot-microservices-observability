# 09 - Grafana Dashboards (Best Practices)

## The "USE" Method
For **Infrastructure** (Host, CPU, Docker container), use the **USE** method:
1.  **U**tilization: How busy is the resource? (e.g., CPU % used)
2.  **S**aturation: Is there a queue? (e.g., Disk I/O wait)
3.  **E**rrors: Are there hardware errors?

## The "RED" Method
For **Microservices** (Request driven), use the **RED** method:
1.  **R**ate: Throughput (ex: 50 requests/sec).
2.  **E**rrors: Failure rate (ex: 2% of requests are 500s).
3.  **D**uration: Latency (ex: P99 is 250ms).

## Designing our Project Dashboard
Our `springboot-dashboard.json` follows the RED method:

### Top Row: High Level Status
*   **Uptime**: Stat panel (up/down).
*   **Total RPS**: Sum of all traffic.
*   **Global Error Rate**: Red if > 1%.

### Second Row: Throughput (Rate)
*   **Time Series**: `rate(http_server_requests_seconds_count)`
*   Grouped by `uri` to see which API is hit most.

### Third Row: Latency (Duration)
*   **Time Series**: P99 Latency.
*   Crucial for finding the "User Service" sleep issues.

### Fourth Row: Logs & Traces
*   Using Grafana's "mixed" datasources to show correlational data.


---
-> [Next: 10 - Grafana Alerting](./10-grafana-alerting.md)
