# 04 - Spring Boot Actuator

## What is Actuator?
Actuator is a sub-project of Spring Boot that adds production-ready features to your application. It exposes **Endpoints**—special URLs that give insight into the running application.

## Key Endpoints

### 1. `/actuator/health`
The most critical endpoint. Kubernetes uses this to know if your pod is alive.
*   **UP**: Everything is good.
*   **DOWN**: Something is broken (DB connection, Disk space).

**Example Response:**
```json
{
  "status": "UP",
  "components": {
    "db": { "status": "UP" },
    "diskSpace": { "status": "UP" }
  }
}
```

### 2. `/actuator/prometheus`
This is specific to our stack. It outputs metrics in a plain-text format that Prometheus understands.

**Try it:**
http://localhost:8081/actuator/prometheus

You will see thousands of lines like:
```text
# HELP jvm_memory_used_bytes The amount of used memory
# TYPE jvm_memory_used_bytes gauge
jvm_memory_used_bytes{area="heap",id="G1 Survivor Space",} 1.2582912E7
```

### 3. `/actuator/metrics`
A JSON view of available metrics. You can drill down:
`http://localhost:8081/actuator/metrics/jvm.memory.used`

### 4. `/actuator/info`
Static info about your build (Git commit, version, build time). Useful for checking "Did my deployment actually work?".

## Security Warning ⚠️
In this project, we exposed ALL endpoints:
```yaml
include: health, info, prometheus, metrics
```
**In Production**: NEVER expose all endpoints to the public internet. Use Spring Security to block access to `/actuator/**` or put them on a separate management port (`management.server.port=9090`) that isn't exposed by your Load Balancer.


---
-> [Next: 05 - Micrometer Metrics](./05-micrometer-metrics.md)
