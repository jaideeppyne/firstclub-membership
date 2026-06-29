package com.firstclub.membership.domain.benefit;

import com.firstclub.membership.domain.enums.BenefitType;

/**
 * A single membership perk and the rule for applying it — the <b>Strategy</b> abstraction at
 * the centre of the benefits subsystem.
 *
 * <p>Each concrete benefit is an immutable, self-contained strategy that knows both its
 * configuration (e.g. discount rate, minimum order value) and how to apply itself to a
 * checkout. A {@code MembershipTier} simply holds a list of {@code Benefit}s, and the
 * {@link BenefitEngine} folds them over a {@link CheckoutContext}.</p>
 *
 * <p>This is intentionally open for extension: introducing a new perk means adding one class
 * that implements this interface — no existing benefit, tier, or engine code changes
 * (Open/Closed Principle).</p>
 */
public interface Benefit {

    /** The category of perk, used for display and de-duplication. */
    BenefitType type();

    /** Human-readable description including this benefit's configuration. */
    String describe();

    /**
     * Apply this benefit to the checkout, contributing discounts, delivery waivers and/or
     * unlocked perks to the {@code quote} accumulator.
     */
    void apply(CheckoutContext context, CheckoutQuote.Builder quote);
}
