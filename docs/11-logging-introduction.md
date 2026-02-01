# 11 - Logging Introduction

## The Problem with Traditional Logging
In a monolith, you `tail -f /var/log/app.log`.
In microservices with 50 containers:
*   You can't ssh into 50 containers.
*   Logs are ephemeral (lost if container restarts).
*   You don't know *which* container handled the request.

## Centralized Logging
We need a system to:
1.  **Collect** logs from all containers.
2.  **Store** them centrally.
3.  **Index** them for searching.
4.  **Visualize** them (Grafana).

## Structured Logging (JSON)
Stop writing text:
`[INFO] User 123 login failed`

Start writing data:
`{"level": "INFO", "userId": "123", "event": "LOGIN_FAILED", "ip": "10.0.0.1"}`

**Why?**
You want to search: `event="LOGIN_FAILED" AND userId="123"`.
Text search (grep) is slow and brittle. JSON search is powerful.

In our project, we use `logback` to output JSON or structured text that Loki can parse.


---
-> [Next: 12 - Loki Logging](./12-loki-logging.md)
