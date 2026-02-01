# Production Deployment Quick Checklist

## ⚠️ STOP! Read This First

This project is currently configured for **DEVELOPMENT/LEARNING** purposes. Before deploying to production:

1. **Read** [`PRODUCTION.md`](./PRODUCTION.md) completely
2. **Address** all security issues listed below
3. **Test** in a staging environment first

---

## 🔴 Critical Security Issues (FIX BEFORE DEPLOYMENT)

### 1. Grafana Has No Authentication
- **Risk**: Anyone can access and modify dashboards
- **Fix**: See `PRODUCTION.md` Section 1

### 2. Trace Sampling at 100%
- **Risk**: High costs, performance degradation
- **Fix**: Change to 5-10% in all `application.yml` files

### 3. No Database Persistence
- **Risk**: All data lost on restart
- **Fix**: Add PostgreSQL/MySQL to docker-compose

### 4. Hardcoded localhost URLs
- **Risk**: Won't work in distributed environment
- **Fix**: Use service discovery or environment variables

---

## ✅ Minimal Production Changes

If you absolutely MUST deploy quickly (staging/internal only):

### Step 1: Secure Grafana
**File**: `docker-compose.yml`

Change from:
```yaml
environment:
  - GF_AUTH_ANONYMOUS_ENABLED=true
  - GF_AUTH_ANONYMOUS_ORG_ROLE=Admin
  - GF_AUTH_DISABLE_LOGIN_FORM=true
```

To:
```yaml
environment:
  - GF_SECURITY_ADMIN_USER=admin
  - GF_SECURITY_ADMIN_PASSWORD=YourSecurePassword123!
```

### Step 2: Reduce Trace Sampling
**Files**: All `services/*/src/main/resources/application.yml`

Change from:
```yaml
probability: 1.0 # Sample 100% for demo
```

To:
```yaml
probability: 0.1 # Sample 10% for production
```

### Step 3: Build Production JARs
```bash
mvn clean package -DskipTests
```

### Step 4: Deploy
```bash
docker-compose up -d
```

---

## 📋 Post-Deployment Verification

```bash
# Check all containers are running
docker ps

# Test API Gateway
curl http://your-server:8080/actuator/health

# Test Grafana (use credentials you set)
curl -u admin:YourPassword http://your-server:3000/api/health

# View logs
docker-compose logs -f api-gateway
```

---

## 🚨 NOT Ready For

- ❌ Public internet exposure
- ❌ High traffic production workloads
- ❌ Compliance requirements (HIPAA, PCI-DSS)
- ❌ Enterprise SLAs

## ✅ Suitable For

- ✅ Internal development environments
- ✅ Learning and training
- ✅ Proof of concepts
- ✅ Staging environments (with the fixes above)

---

For full production deployment, **READ [`PRODUCTION.md`](./PRODUCTION.md)**.
