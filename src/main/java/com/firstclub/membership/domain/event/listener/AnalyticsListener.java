package com.firstclub.membership.domain.event.listener;

import com.firstclub.membership.domain.event.DomainEvent;
import com.firstclub.membership.domain.event.DomainEventListener;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.LongAdder;

/**
 * Tallies events by type for lightweight, lock-free analytics. {@link LongAdder} gives high
 * throughput under concurrent increments, which is exactly the access pattern for counters.
 */
public final class AnalyticsListener implements DomainEventListener {

    private final ConcurrentMap<String, LongAdder> countsByType = new ConcurrentHashMap<>();

    @Override
    public void onEvent(DomainEvent event) {
        countsByType.computeIfAbsent(event.type(), t -> new LongAdder()).increment();
    }

    public long countOf(String eventType) {
        LongAdder adder = countsByType.get(eventType);
        return adder == null ? 0L : adder.sum();
    }

    /** Snapshot of all counters. */
    public Map<String, Long> snapshot() {
        Map<String, Long> result = new LinkedHashMap<>();
        countsByType.forEach((type, adder) -> result.put(type, adder.sum()));
        return result;
    }
}
