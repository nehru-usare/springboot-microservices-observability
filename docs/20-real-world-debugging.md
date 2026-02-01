# 20 - Real World Debugging Scenarios

## Scenario 1: "The Website is Slow"
**User Complaint**: "Checkout is taking forever."

**Debugging Steps**:
1.  **Grafana**: Check `Order Service` Latency Dashboard.
    *   Is it global? (Yes)
    *   P95 is 2.5s.
2.  **Trace**: Click on a slow point in the graph or query Tempo for `duration > 2s`.
3.  **Waterfall**:
    *   `Order Service` (2.5s)
        *   `User Service` (2.4s) - **The culprit!**
        *   `Payment Service` (0.1s)
4.  **Conclusion**: Order service is innocent. User Service is the bottleneck.

## Scenario 2: "I got an Error Message"
**User Complaint**: "I tried to buy, got 'System Error'."

**Debugging Steps**:
1.  **Loki**: Query `{application="order-service"} |= "error"`.
2.  **Log**: Found `500 Internal Server Error`.
3.  **Correlation**: Click the `traceId` on that log.
4.  **Tempo**:
    *   `Order Service` (500)
        *   `Payment Service` (500) -> Log: "Payment Gateway Timeout".
5.  **Root Cause**: Payment Service failed.
6.  **Fix**: Retry logic in Order Service?

## Scenario 3: "Memory Leak?"
**Alert**: "JVM Memory > 90%".

**Debugging Steps**:
1.  **Grafana**: JVM Dashboard.
    *   Memory saw-tooth pattern (normal GC) becomes a flat line at 100%.
2.  **Logs**: Check for `OutOfMemoryError`.
3.  **Resolution**: Reboot (Short term). Analyze Heap Dump (Long term).


---
-> [Next: 21 - End to End Flow](./21-final-end-to-end-flow.md)
