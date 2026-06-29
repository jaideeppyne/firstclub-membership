package com.firstclub.membership.api.dto.request;

import com.firstclub.membership.domain.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** Request body to record a shopping order (drives activity-based tier qualification). */
public record PlaceOrderRequest(
        @NotNull @Positive BigDecimal amount,
        String currency,
        OrderStatus status) {

    public String currencyOrDefault() {
        return currency == null || currency.isBlank() ? "INR" : currency;
    }

    public OrderStatus statusOrDefault() {
        return status == null ? OrderStatus.PLACED : status;
    }
}
