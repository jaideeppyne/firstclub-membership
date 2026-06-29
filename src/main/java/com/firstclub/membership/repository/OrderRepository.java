package com.firstclub.membership.repository;

import com.firstclub.membership.domain.model.Order;

import java.time.Instant;
import java.util.List;

/** Persistence port for {@link Order}s, the raw data behind activity-based tier qualification. */
public interface OrderRepository {

    Order save(Order order);

    List<Order> findByUserId(String userId);

    /** Orders placed at or after {@code since} that count towards activity (not cancelled). */
    List<Order> findActivityByUserSince(String userId, Instant since);

    List<Order> findAll();
}
