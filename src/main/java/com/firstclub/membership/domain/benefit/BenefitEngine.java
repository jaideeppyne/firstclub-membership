package com.firstclub.membership.domain.benefit;

import java.util.List;

/**
 * Applies a member's benefits to a checkout, folding each {@link Benefit} over a shared
 * {@link CheckoutQuote.Builder}. The engine is deliberately tiny and stateless — all behaviour
 * lives in the individual strategy objects — which makes it trivially thread-safe and means
 * adding a new perk never touches this class.
 */
public final class BenefitEngine {

    /**
     * Price out a checkout by applying, in order, every benefit granted by the member's tier.
     *
     * @param context the checkout (member, tier, cart)
     * @param benefits the benefits granted by the member's tier
     * @return an immutable, fully priced {@link CheckoutQuote}
     */
    public CheckoutQuote priceCheckout(CheckoutContext context, List<Benefit> benefits) {
        CheckoutQuote.Builder builder =
                CheckoutQuote.builder(context.subtotal(), context.getCart().getBaseDeliveryFee());
        for (Benefit benefit : benefits) {
            benefit.apply(context, builder);
        }
        return builder.build();
    }
}
