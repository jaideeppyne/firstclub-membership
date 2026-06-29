package com.firstclub.membership.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.List;

/** Request body to price a cart at checkout for a given user. */
public record CheckoutQuoteRequest(
        @NotEmpty @Valid List<CheckoutLineRequest> lines,
        @NotNull @PositiveOrZero BigDecimal baseDeliveryFee,
        String currency) {

    public String currencyOrDefault() {
        return currency == null || currency.isBlank() ? "INR" : currency;
    }
}
