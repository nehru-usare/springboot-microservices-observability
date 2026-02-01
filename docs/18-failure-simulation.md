# 18 - Failure Simulation

To learn observability, we broke the app on purpose.

## 1. Latency (The User Service)
In `UserController.java`, we added:
```java
// Occasional 1-2s sleep
if (random.nextInt(10) > 8) {
    Thread.sleep(1000 + random.nextInt(1000));
}
```
**Observing it**:
*   Look at "P99 Latency". Average will stay low (200ms), but P99 will spike to >1s.

## 2. Error Rate (The Payment Service)
In `PaymentController.java`:
```java
if (random.nextInt(100) < 5) {
    throw new RuntimeException("DB Connection Timeout");
}
```
**Observing it**:
*   Look at "Error Rate" panel.
*   Look at "Success vs Failure" pie chart.

## 3. Distributed Chain
When `Payment` fails 5% of the time, `Order` service also fails (unless we handle it).
**Trace View**: shows `Order` (500) -> `Payment` (500). Reliability issues propagate!


---
-> [Next: 19 - Production Observability](./19-production-observability.md)
