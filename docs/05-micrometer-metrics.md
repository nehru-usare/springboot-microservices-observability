# 05 - Micrometer Metrics

## What is Micrometer?
Think of Micrometer as **SLF4J for Metrics**.
-   You write code against the Micrometer API (`registry.counter(...)`).
-   Micrometer sends it to Prometheus, Datadog, New Relic, etc.

## Metric Types

### 1. Counter
**"How many times did X happen?"**
-   Always goes UP (monotonically increasing).
-   Examples: `orders_placed_total`, `http_requests_total`, `errors_total`.
-   **Code**:
    ```java
    registry.counter("orders.created").increment();
    ```

### 2. Gauge
**"What is the current value of X?"**
-   Can go UP and DOWN.
-   Examples: `cpu_usage`, `memory_used`, `active_threads`, `cart_items_count`.
-   **Code**:
    ```java
    List<String> cache = new ArrayList<>();
    registry.gauge("cache.size", cache, List::size);
    ```

### 3. Timer (The most useful one!)
**"How long did X take?"** + **"How many times?"**
-   Measures latency AND frequency.
-   **Code**:
    ```java
    Timer.Sample sample = Timer.start(registry);
    // ... do logic ...
    sample.stop(registry.timer("api.latency"));
    ```
-   **Annotation Way**:
    ```java
    @Timed(value = "user.lookup", description = "Time to lookup user")
    public User getUser() { ... }
    ```

## Dimensionality (Tags/Labels)
This is the superpower of modern metrics.
Instead of `orders_placed_usa` and `orders_placed_eu`, we use:
`orders_placed_total{region="USA"}`
`orders_placed_total{region="EU"}`

**Why?**
Allows you to query:
-   `sum(orders_placed_total)` -> Global total.
-   `orders_placed_total{region="USA"}` -> Just USA.

**Example from our Project**:
In `PaymentController`:
```java
registry.counter("payment.processed", "status", "success").increment();
registry.counter("payment.processed", "status", "failure").increment();
// Query failure rate: failure / (success + failure)
```


---
-> [Next: 06 - Prometheus Basics](./06-prometheus-basics.md)
