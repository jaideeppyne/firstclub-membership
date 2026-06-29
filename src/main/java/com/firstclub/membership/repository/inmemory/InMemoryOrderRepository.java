package com.firstclub.membership.repository.inmemory;

import com.firstclub.membership.domain.model.Order;
import com.firstclub.membership.repository.OrderRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/** Thread-safe in-memory {@link OrderRepository}. */
public final class InMemoryOrderRepository implements OrderRepository {

    private final ConcurrentMap<String, Order> store = new ConcurrentHashMap<>();

    @Override
    public Order save(Order order) {
        store.put(order.getId(), order);
        return order;
    }

    @Override
    public List<Order> findByUserId(String userId) {
        return store.values().stream()
                .filter(o -> o.getUserId().equals(userId))
                .sorted(Comparator.comparing(Order::getPlacedAt))
                .collect(Collectors.toList());
    }

    @Override
    public List<Order> findActivityByUserSince(String userId, Instant since) {
        return store.values().stream()
                .filter(o -> o.getUserId().equals(userId))
                .filter(Order::countsTowardsActivity)
                .filter(o -> !o.getPlacedAt().isBefore(since))
                .collect(Collectors.toList());
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(store.values());
    }
}
