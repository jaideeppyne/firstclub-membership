package com.firstclub.membership.api.dto.response;

import com.firstclub.membership.domain.enums.OrderStatus;
import com.firstclub.membership.domain.model.Order;

import java.time.Instant;

public record OrderResponse(String id, String userId, MoneyResponse amount, OrderStatus status, Instant placedAt) {

    public static OrderResponse of(Order order) {
        return new OrderResponse(order.getId(), order.getUserId(), MoneyResponse.of(order.getAmount()),
                order.getStatus(), order.getPlacedAt());
    }
}
