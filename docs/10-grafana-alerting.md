# 10 - Grafana Alerting

## Evolution of Alerting
*   **Old Way**: Defining alerts in `prometheus.yml` (AlertManager). Good but hard to manage.
*   **New Way**: Grafana Unified Alerting. Manage alerts via UI for both Metrics and Logs.

## Rules of Good Alerting
**"Alert Fatigue"** is real. If you get 100 emails a day, you will ignore the one that matters.

### 1. Alert on Symptoms, not Causes
*   **Bad Alert**: "CPU > 80%". (Why? Maybe standard Java GC spike. Is anyone hurt?)
*   **Good Alert**: "Latency > 2s" or "Error Rate > 5%". (Users are definitely suffering).

### 2. Paging vs. Ticket
*   **Page (Wake up at 3 AM)**: System is down, revenue is lost, SLAs broken.
*   **Ticket (Jira/Slack)**: Disk is 80% full (will be full in 2 days). Fix it tomorrow.

## Setting up an Alert in Grafana
1.  **New Alert Rule**.
2.  Define Query: `sum(rate(http_server_requests_seconds_count{status="500"}[5m])) > 0`.
3.  Define Condition: "If Value > 0 for 5 minutes". (Prevents blip/noise alerts).
4.  **Contact Point**: Slack Webhook, Email, PagerDuty.

## In our Project
We manually look at dashboards, but try creating an alert for **Payment Service Failure**:
*   Query: `increase(payment_processed_total{status="failure"}[1m])`
*   Threshold: Is above 2.


---
-> [Next: 11 - Logging Introduction](./11-logging-introduction.md)
