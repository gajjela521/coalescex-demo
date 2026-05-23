package io.coalescex.demo.service;

import com.github.gajjela521.coalescex.RequestCoalescer;
import io.coalescex.demo.model.Quote;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class QuoteService {

    private static final long DOWNSTREAM_LATENCY_MS = 200;

    private final RequestCoalescer<String, Quote> coalescer = RequestCoalescer.create();
    private final AtomicInteger downstreamCallCount = new AtomicInteger(0);

    public Quote fetchQuote(String symbol) {
        return coalescer.compute(symbol, () -> {
            downstreamCallCount.incrementAndGet();
            simulateDownstream();
            double price = 100 + ThreadLocalRandom.current().nextDouble() * 4900;
            return new Quote(symbol, Math.round(price * 100.0) / 100.0, System.currentTimeMillis());
        });
    }

    public void resetStats() {
        downstreamCallCount.set(0);
    }

    public int getDownstreamCallCount() {
        return downstreamCallCount.get();
    }

    private void simulateDownstream() {
        try {
            Thread.sleep(DOWNSTREAM_LATENCY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
