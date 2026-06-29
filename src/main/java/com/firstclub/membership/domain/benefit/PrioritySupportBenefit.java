package com.firstclub.membership.domain.benefit;

import com.firstclub.membership.domain.enums.BenefitType;

/**
 * Grants priority customer support — typically reserved for premium tiers. A "perk" benefit
 * with no direct monetary effect on the cart.
 */
public final class PrioritySupportBenefit implements Benefit {

    @Override
    public BenefitType type() {
        return BenefitType.PRIORITY_SUPPORT;
    }

    @Override
    public String describe() {
        return "Priority customer support";
    }

    @Override
    public void apply(CheckoutContext context, CheckoutQuote.Builder quote) {
        quote.unlockPerk("Priority support")
                .recordApplied(describe());
    }
}
