# 13 - Distributed Tracing

## The "Murder Mystery"
A user clicks "Buy". They get a 500 Error.
Architecture:
`Web` -> `Order` -> `Inventory` -> `Database`.

Where did it fail?
*   Did `Web` fail to call `Order`?
*   Did `Order` time out waiting for `Inventory`?
*   Did `Inventory` crash?

Logs alone are hard because you have 4 different log files.
**Distributed Tracing** solves this by threading a unique ID (`traceId`) through the entire call chain.

## Core Terminology
*   **Trace**: The entire journey of a request. (e.g., "Buy Product"). ID: `abc-123`.
*   **Span**: A single work unit. (e.g., "Order Service HTTP POST"). ID: `span-55`.
    *   Spans have a **Parent**. "Order Span" is child of "Web Span".
*   **Tags/Attributes**: Key-values on a span. (`http.method=POST`, `db.statement="SELECT..."`).

## Propagation
How does `Inventory` know the ID created by `Web`?
**HTTP Headers!**
Standard: W3C Trace Context (`traceparent` header).
`traceparent: 00-65a123...-spanid...-01`

Spring Boot uses Micrometer Tracing (formerly Sleuth) to automatically inject these headers into `RestTemplate` and `WebClient`.


---
-> [Next: 14 - Tempo Tracing](./14-tempo-tracing.md)
