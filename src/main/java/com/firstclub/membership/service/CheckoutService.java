package com.firstclub.membership.service;

import com.firstclub.membership.common.exception.EntityNotFoundException;
import com.firstclub.membership.domain.benefit.BenefitEngine;
import com.firstclub.membership.domain.benefit.CheckoutContext;
import com.firstclub.membership.domain.benefit.CheckoutQuote;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.model.Cart;
import com.firstclub.membership.domain.model.MembershipTier;
import com.firstclub.membership.domain.subscription.Subscription;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.repository.SubscriptionRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * The bridge between membership and the shopping/checkout journey. Given a user's cart, it
 * applies the perks of their <em>active</em> membership tier (free delivery, extra discounts,
 * unlocked deals) to produce a final {@link CheckoutQuote}.
 *
 * <p>The operation is intentionally side-effect free: it reads the membership but never mutates
 * it, so it is safe to call repeatedly and concurrently while the customer edits their cart.</p>
 */
public final class CheckoutService {

    private final SubscriptionRepository subscriptionRepository;
    private final MembershipTierRepository tierRepository;
    private final BenefitEngine benefitEngine;
    private final Clock clock;

    public CheckoutService(SubscriptionRepository subscriptionRepository,
                           MembershipTierRepository tierRepository,
                           BenefitEngine benefitEngine,
                           Clock clock) {
        this.subscriptionRepository = Objects.requireNonNull(subscriptionRepository);
        this.tierRepository = Objects.requireNonNull(tierRepository);
        this.benefitEngine = Objects.requireNonNull(benefitEngine);
        this.clock = Objects.requireNonNull(clock);
    }

    public CheckoutQuote priceCheckout(String userId, Cart cart) {
        Optional<Subscription> active = subscriptionRepository.findActiveByUserId(userId);
        Instant now = clock.instant();

        if (active.isPresent()
                && active.get().getStatus() == SubscriptionStatus.ACTIVE
                && !active.get().isExpiredAt(now)) {
            Subscription subscription = active.get();
            MembershipTier tierConfig = tierRepository.findByLevel(subscription.getTier())
                    .orElseThrow(() -> new EntityNotFoundException("MembershipTier", subscription.getTier()));
            CheckoutContext context = new CheckoutContext(userId, subscription.getTier(), cart);
            return benefitEngine.priceCheckout(context, tierConfig.getBenefits());
        }

        // Non-member (or lapsed): no membership perks; pay list price plus standard delivery.
        return CheckoutQuote.builder(cart.subtotal(), cart.getBaseDeliveryFee()).build();
    }
}
