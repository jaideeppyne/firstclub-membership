package com.firstclub.membership.domain.benefit;

import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.model.Cart;
import com.firstclub.membership.domain.vo.Money;

import java.util.Objects;

/**
 * Immutable input to benefit evaluation at checkout: who is checking out, at which tier, with
 * what cart. Passing a single context object (rather than a long parameter list) keeps the
 * {@link Benefit} contract stable as new contextual data is added later.
 */
public final class CheckoutContext {

    private final String userId;
    private final TierLevel tier;
    private final Cart cart;

    public CheckoutContext(String userId, TierLevel tier, Cart cart) {
        this.userId = Objects.requireNonNull(userId, "userId");
        this.tier = Objects.requireNonNull(tier, "tier");
        this.cart = Objects.requireNonNull(cart, "cart");
    }

    public String getUserId() {
        return userId;
    }

    public TierLevel getTier() {
        return tier;
    }

    public Cart getCart() {
        return cart;
    }

    public Money subtotal() {
        return cart.subtotal();
    }

    public String currency() {
        return cart.getCurrency();
    }
}
