# CoalesceX Demo — With Request Coalescing

**Live proof that CoalesceX eliminates thundering-herd backend storms.** This app wraps the same simulated backend as the [baseline demo](https://github.com/gajjela521/coalescex-demo-baseline) — but with `RequestCoalescer` added in 3 lines. The result: 50 concurrent requests collapse into 1 backend call.

[![Deploy on Railway](https://railway.com/button.svg)](https://railway.com/template/new?repo=https%3A%2F%2Fgithub.com%2Fgajjela521%2Fcoalescex-demo)

---

## The Numbers

| Metric | Baseline | **With CoalesceX** |
|--------|----------|--------------------|
| Backend calls for 50 concurrent requests | 50 | **1** |
| Backend calls for 200 concurrent requests | 200 | **1** |
| Backend load reduction | 0% | **98–99%** |
| Latency change | — | negligible |
| Code change | — | **3 lines** |

---

## Live Benchmark API

```
GET /api/benchmark?concurrency=50&symbol=AAPL
```

Example response (50 concurrent callers, 1 backend call):
```json
{
  "concurrency": 50,
  "downstreamCalls": 1,
  "savedDownstreamCalls": 49,
  "reductionPercent": 98.0,
  "wallClockMs": 205,
  "avgLatencyMs": 201.3,
  "medianLatencyMs": 201,
  "p95LatencyMs": 204,
  "p99LatencyMs": 206,
  "verdict": "PERFECT — 50 requests → 1 backend call (49 coalesced)"
}
```

```
GET /api/quote/{symbol}   — single quote fetch (200 ms simulated latency)
GET /                     — interactive benchmark UI
```

---

## The 3-Line Integration

```java
// 1. Declare the coalescer (once, as a bean or field)
var coalescer = RequestCoalescer.<String, Quote>create();

// 2. Wrap your existing service call:
return coalescer.compute(symbol, () -> db.fetchQuote(symbol));
// ↑ that's it — all concurrent callers for the same symbol share one DB call
```

Maven dependency:
```xml
<dependency>
    <groupId>io.github.gajjela521</groupId>
    <artifactId>coalescex</artifactId>
    <version>1.2.0</version>
</dependency>
```

---

## Running Locally

Requirements: Java 21+, Maven 3.9+

```bash
git clone https://github.com/gajjela521/coalescex-demo.git
cd coalescex-demo
mvn spring-boot:run
# open http://localhost:8080
```

---

## Deploying to Railway

1. Click **Deploy on Railway** above
2. Connect your GitHub account
3. Done — the app is live in ~2 minutes

---

## How It Works

When 50 threads concurrently call `coalescer.compute("AAPL", loader)`:

1. Thread #1 wins the race — dispatches the loader on a Virtual Thread
2. Threads #2–50 detect an in-flight future for the same key and **join it**
3. The loader runs once, resolves the future
4. All 50 threads receive the result simultaneously

No `synchronized`, no locks, no carrier-thread pinning. Built for Java 21+ Virtual Threads.

---

## CoalesceX Library

[github.com/gajjela521/CoalesceX](https://github.com/gajjela521/CoalesceX) · [Maven Central](https://central.sonatype.com/artifact/io.github.gajjela521/coalescex)

---

## License

Apache 2.0
