package com.firstclub.membership.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** A single line in a checkout-quote request. */
public record CheckoutLineRequest(
        @NotBlank String sku,
        String category,
        @NotNull @PositiveOrZero BigDecimal unitPrice,
        @Positive int quantity) {
}
