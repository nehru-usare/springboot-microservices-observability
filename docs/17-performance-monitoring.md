# 17 - Performance Monitoring

## JVM Metrics
Java runs on the JVM. Measuring HTTP is not enough; you must measure the engine.

### Key Metrics to Watch
1.  **Heap Memory**: `jvm_memory_used_bytes`. If this hits max, you get OOM (Out of Memory) crash.
2.  **GC (Garbage Collection)**: `jvm_gc_pause_seconds`.
    *   **Stop-the-world**: If GC takes 1s, your app freezes for 1s.
    *   High GC time = Memory Leak or Under-provisioned.
3.  **Threads**: `jvm_threads_live_threads`.
    *   If this flatlines at max (e.g., 200 for Tomcat), you are rejecting requests.

## System Metrics
*   **CPU Throttling**: If using Kubernetes/Docker limits, check if `container_cpu_cfs_throttled_seconds_total` is rising. It means you are hitting your CPU limit and Docker is freezing your app.

## Profiling (Advanced)
If Metrics/Traces say "Code is slow" but not "DB is slow", you need **Profiling** (Flame Graphs).
*   Grafana Phlare (now merged into **Pyroscope**) allows continuous profiling. (Out of scope for this project, but good to know).


---
-> [Next: 18 - Failure Simulation](./18-failure-simulation.md)
