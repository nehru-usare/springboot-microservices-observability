# 03 - Spring Boot Microservices Basics

## Why Spring Boot 3?
Spring Boot 3 is the new standard, based on Java 17 and Jakarta EE 9. It provides native observability support, meaning we don't need complex agents for basic insights.

## Key Dependencies for Observability

In every `pom.xml`, you will see these 4 horsemen of observability:

```xml
<!-- 1. The Core: Exposes endpoints like /actuator/health -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>

<!-- 2. The Metrics Format: Formats metrics for Prometheus -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>

<!-- 3. The Trace Bridge: Connects Micrometer Tracing to OpenTelemetry -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-otel</artifactId>
</dependency>

<!-- 4. The Exporter: Sends Traces to external systems (Tempo/Jaeger) -->
<dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-exporter-otlp</artifactId>
</dependency>
```

## Configuring Observability (`application.yml`)

Spring Boot 3 simplifies configuration. Previously, you needed extensive sleuth configs. Now:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health, info, prometheus, metrics # Expose everything
  tracing:
    sampling:
      probability: 1.0 # 1.0 = Keep 100% of traces (Don't do this in Prod, use 0.1)
```

## The Role of Docker
Microservices don't live in isolation. We use `docker-compose` to spin up our "Production on Laptop".
-   Each service has a `Dockerfile`.
-   We use multi-stage builds to keep images small (using `alpine` JRE).
-   Services talk to each other via service names (e.g., `http://user-service:8081`).


---
-> [Next: 04 - Actuator](./04-spring-boot-actuator.md)
