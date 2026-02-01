# Production Deployment Guide

## ⚠️ CRITICAL: Pre-Production Checklist

Before deploying this project to production, you **MUST** address the following items. This project is currently configured for **development/learning** purposes.

---

## 🔒 Security Issues

### 1. Grafana Anonymous Access (HIGH PRIORITY)
**Current State**: Anonymous login is ENABLED with Admin role.

**File**: `docker-compose.yml` (lines 37-39)
```yaml
environment:
  - GF_AUTH_ANONYMOUS_ENABLED=true
  - GF_AUTH_ANONYMOUS_ORG_ROLE=Admin
  - GF_AUTH_DISABLE_LOGIN_FORM=true
```

**Production Fix**:
```yaml
environment:
  - GF_SECURITY_ADMIN_USER=admin
  - GF_SECURITY_ADMIN_PASSWORD=${GRAFANA_ADMIN_PASSWORD}  # Use env variable
  # Remove all anonymous auth settings
```

**Action**: 
- Remove anonymous access
- Create proper admin credentials
- Set up user authentication (LDAP, OAuth, etc.)

---

### 2. Exposed Actuator Endpoints (MEDIUM PRIORITY)
**Current State**: All actuator endpoints exposed without authentication.

**File**: All `application.yml` files
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health, info, prometheus, metrics
```

**Production Fix**:
Add Spring Security to protect actuator endpoints:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

Then configure:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health, prometheus
      base-path: /actuator
  endpoint:
    health:
      show-details: when-authorized
```

**Action**: Limit exposed endpoints and add authentication.

---

## 📊 Performance & Cost Optimization

### 3. Trace Sampling at 100% (HIGH PRIORITY)
**Current State**: Every request generates a trace (expensive at scale).

**File**: All service `application.yml` files
```yaml
management:
  tracing:
    sampling:
      probability: 1.0 # Sample 100% for demo
```

**Production Recommendation**:
```yaml
management:
  tracing:
    sampling:
      probability: 0.1  # Sample 10% of requests
      # Or use adaptive sampling based on error/latency
```

**Impact**: 
- 100% sampling = High storage costs in Tempo
- 100% sampling = Performance overhead
- Recommended: 1-10% for production

**Action**: Reduce to 5-10% or implement adaptive sampling.

---

### 4. Loki/Tempo Storage Configuration
**Current State**: Using ephemeral storage (`/tmp` directories).

**Files**: 
- `observability/loki/loki-config.yaml` 
- `observability/tempo/tempo-config.yaml`

**Production Fix**:
- Use persistent volumes (S3, GCS, Azure Blob)
- Configure retention policies
- Set up compaction and cleanup jobs

**Action**: Replace local storage with cloud object storage.

---

## 🏗️ Infrastructure Changes Needed

### 5. Service Discovery
**Current State**: Hardcoded `localhost` URLs.

**File**: `services/api-gateway/src/main/resources/application.yml`
```yaml
routes:
  - id: user-service
    uri: http://localhost:8081
```

**Production Options**:
1. **Kubernetes**: Use service DNS (`http://user-service:8081`)
2. **Docker Swarm**: Use service names
3. **Consul/Eureka**: Implement service discovery

**Action**: Replace localhost with proper service mesh/discovery.

---

### 6. Database Not Included
**Current State**: Services use in-memory data (no persistence).

**Production Requirements**:
- Add PostgreSQL/MySQL for relational data
- Add Redis for caching
- Update docker-compose with database services
- Configure connection pooling (HikariCP)

---

### 7. Network Configuration
**Current State**: All services on one Docker network with host ports exposed.

**Production Recommendations**:
```yaml
networks:
  frontend:  # For API Gateway only
  backend:   # For internal services
  observability:  # For monitoring stack
```

**Action**: Implement network segmentation.

---

## 🔧 Application Configuration

### 8. Environment-Specific Configs
**Current Recommendation**: Use Spring Profiles

Create separate config files:
- `application-dev.yml`
- `application-staging.yml`
- `application-prod.yml`

**Example**:
```yaml
# application-prod.yml
spring:
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: ${USER_SERVICE_URL}  # From environment
```

---

### 9. Secrets Management
**Current State**: No secrets (all defaults).

**Production Requirements**:
- Use HashiCorp Vault, AWS Secrets Manager, or Azure Key Vault
- Never hardcode:
  - Database passwords
  - API keys
  - OAuth tokens
  - Encryption keys

---

### 10. Logging Configuration
**Current State**: Loki appender points to `http://localhost:3100`.

**Files**: All `logback-spring.xml` files
```xml
<url>http://localhost:3100/loki/api/v1/push</url>
```

**Production Fix**:
```xml
<url>${LOKI_URL:http://loki:3100/loki/api/v1/push}</url>
```

Use environment variables for all external service URLs.

---

## ✅ DevTools (Already Handled Correctly)
**Current State**: DevTools added with `optional=true` and `scope=runtime`.

✅ **This is CORRECT**. DevTools will NOT be included in production JARs when built with `mvn package`.

---

## 🚀 Recommended Production Architecture

### Option 1: Kubernetes (Recommended)
```
1. Package services as Docker images
2. Deploy via Helm charts
3. Use K8s ConfigMaps and Secrets
4. Implement Horizontal Pod Autoscaling
5. Set up Ingress for API Gateway
6. Use managed Prometheus (AWS AMP, GCP Managed Prometheus)
```

### Option 2: Docker Swarm
```
1. Create production docker-compose.yml
2. Use Docker secrets
3. Configure replicas for each service
4. Set up Traefik as reverse proxy
5. Use external volumes for data persistence
```

### Option 3: VM/Bare Metal
```
1. Build JARs: mvn clean package
2. Run as systemd services
3. Use NGINX as reverse proxy
4. Configure external Prometheus/Grafana
5. Use process managers (PM2, Supervisor)
```

---

## 📋 Pre-Deployment Checklist

### Security
- [ ] Disable Grafana anonymous access
- [ ] Add authentication to actuator endpoints
- [ ] Configure HTTPS/TLS
- [ ] Set up CORS policies
- [ ] Implement rate limiting
- [ ] Scan images for vulnerabilities

### Performance
- [ ] Reduce trace sampling to 5-10%
- [ ] Configure JVM heap sizes (`-Xmx`, `-Xms`)
- [ ] Set up connection pooling
- [ ] Configure cache TTLs
- [ ] Enable GZip compression

### Reliability
- [ ] Add health checks for all services
- [ ] Configure retry policies
- [ ] Set up circuit breakers (Resilience4j)
- [ ] Define resource limits (CPU, Memory)
- [ ] Configure log rotation

### Monitoring
- [ ] Set up alerting rules in Prometheus
- [ ] Create runbooks for alerts
- [ ] Configure PagerDuty/Opsgenie
- [ ] Set retention policies (logs, traces, metrics)
- [ ] Test alert delivery

### Data
- [ ] Add database services
- [ ] Configure backups
- [ ] Set up replication
- [ ] Test disaster recovery
- [ ] Implement data migration scripts

---

## 🔥 Quick Production Deployment (Minimal)

If you need to deploy **quickly** (not recommended for production-production):

### 1. Update `docker-compose.yml`
```yaml
# Change Grafana env
GF_SECURITY_ADMIN_PASSWORD: "ChangeMe123!"
# Remove anonymous settings
```

### 2. Update `application.yml` (all services)
```yaml
management:
  tracing:
    sampling:
      probability: 0.1  # Change from 1.0
```

### 3. Build and Deploy
```bash
mvn clean package -DskipTests
docker-compose up -d
```

### 4. Post-Deployment
```bash
# Check all services are up
docker ps

# View logs
docker-compose logs -f

# Test endpoints
curl http://your-server:8080/actuator/health
```

---

## 📞 Need Help?

For production deployment assistance:
1. Review the included documentation in `docs/19-production-observability.md`
2. Consult Spring Boot Production Best Practices
3. Review OWASP security guidelines
4. Consider hiring a DevOps consultant

---

**FINAL WARNING**: This project is designed for **learning and development**. DO NOT deploy as-is to a public production environment without addressing the security and scalability concerns listed above.
