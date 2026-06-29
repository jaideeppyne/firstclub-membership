package com.firstclub.membership.domain.benefit;

import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.vo.Money;

import java.util.Objects;

/**
 * Waives the delivery fee once the cart subtotal reaches a configurable threshold.
 * Configuring {@code minOrderValue} to zero makes delivery unconditionally free.
 */
public final class FreeDeliveryBenefit implements Benefit {

    private final Money minOrderValue;

    public FreeDeliveryBenefit(Money minOrderValue) {
        this.minOrderValue = Objects.requireNonNull(minOrderValue, "minOrderValue");
    }

    @Override
    public BenefitType type() {
        return BenefitType.FREE_DELIVERY;
    }

    @Override
    public String describe() {
        return minOrderValue.isZero()
                ? "Free delivery on all orders"
                : "Free delivery on orders of " + minOrderValue + " or more";
    }

    @Override
    public void apply(CheckoutContext context, CheckoutQuote.Builder quote) {
        if (context.subtotal().isGreaterThanOrEqualTo(minOrderValue)) {
            quote.waiveDelivery()
                    .unlockPerk("Free delivery")
                    .recordApplied(describe());
        }
    }
}
