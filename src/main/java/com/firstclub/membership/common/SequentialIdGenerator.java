package com.firstclub.membership.common;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe, monotonic id generator producing readable ids like {@code SUB-1}, {@code SUB-2}.
 * A separate counter is kept per prefix using {@link AtomicLong}, so concurrent callers never
 * receive a duplicate id without any explicit locking.
 */
public final class SequentialIdGenerator implements IdGenerator {

    private final ConcurrentHashMap<String, AtomicLong> counters = new ConcurrentHashMap<>();

    @Override
    public String nextId(String prefix) {
        AtomicLong counter = counters.computeIfAbsent(prefix, p -> new AtomicLong(0));
        return prefix + "-" + counter.incrementAndGet();
    }
}
