package com.firstclub.membership.domain.model;

import com.firstclub.membership.common.exception.ValidationException;
import com.firstclub.membership.domain.enums.OrderStatus;
import com.firstclub.membership.domain.vo.Money;

import java.time.Instant;
import java.util.Objects;

/**
 * A completed shopping order. Orders are the raw signal behind activity-based tier
 * qualification: the engine counts how many a user placed and totals their value over a
 * rolling window.
 */
public final class Order {

    private final String id;
    private final String userId;
    private final Money amount;
    private final OrderStatus status;
    private final Instant placedAt;

    private Order(Builder b) {
        this.id = b.id;
        this.userId = b.userId;
        this.amount = b.amount;
        this.status = b.status;
        this.placedAt = b.placedAt;
    }

    public boolean countsTowardsActivity() {
        return status.countsTowardsActivity();
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public Money getAmount() {
        return amount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String id;
        private String userId;
        private Money amount;
        private OrderStatus status = OrderStatus.PLACED;
        private Instant placedAt = Instant.now();

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public Builder amount(Money amount) {
            this.amount = amount;
            return this;
        }

        public Builder status(OrderStatus status) {
            this.status = status;
            return this;
        }

        public Builder placedAt(Instant placedAt) {
            this.placedAt = placedAt;
            return this;
        }

        public Order build() {
            if (id == null || id.trim().isEmpty()) {
                throw new ValidationException("Order id is required");
            }
            if (userId == null || userId.trim().isEmpty()) {
                throw new ValidationException("Order userId is required");
            }
            if (amount == null || amount.isNegative()) {
                throw new ValidationException("Order amount must be non-negative");
            }
            Objects.requireNonNull(status, "status");
            Objects.requireNonNull(placedAt, "placedAt");
            return new Order(this);
        }
    }
}
