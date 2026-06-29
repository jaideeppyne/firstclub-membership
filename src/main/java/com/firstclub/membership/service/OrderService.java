package com.firstclub.membership.service;

import com.firstclub.membership.common.IdGenerator;
import com.firstclub.membership.common.exception.EntityNotFoundException;
import com.firstclub.membership.domain.enums.OrderStatus;
import com.firstclub.membership.domain.model.Order;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.repository.OrderRepository;
import com.firstclub.membership.repository.UserRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Records shopping orders. Orders are deliberately part of this system because they are the
 * activity signal that drives automatic tier qualification.
 */
public final class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final IdGenerator idGenerator;
    private final Clock clock;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository,
                        IdGenerator idGenerator, Clock clock) {
        this.orderRepository = Objects.requireNonNull(orderRepository);
        this.userRepository = Objects.requireNonNull(userRepository);
        this.idGenerator = Objects.requireNonNull(idGenerator);
        this.clock = Objects.requireNonNull(clock);
    }

    public Order placeOrder(String userId, Money amount, OrderStatus status) {
        return placeOrder(userId, amount, status, clock.instant());
    }

    /** Overload that allows back-dating an order — used to seed historical activity for demos/tests. */
    public Order placeOrder(String userId, Money amount, OrderStatus status, Instant placedAt) {
        requireUser(userId);
        Order order = Order.builder()
                .id(idGenerator.nextId("ORD"))
                .userId(userId)
                .amount(amount)
                .status(status == null ? OrderStatus.PLACED : status)
                .placedAt(placedAt)
                .build();
        return orderRepository.save(order);
    }

    public List<Order> listOrders(String userId) {
        requireUser(userId);
        return orderRepository.findByUserId(userId);
    }

    private void requireUser(String userId) {
        if (!userRepository.findById(userId).isPresent()) {
            throw new EntityNotFoundException("User", userId);
        }
    }
}
