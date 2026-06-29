package com.firstclub.membership.domain.benefit;

import com.firstclub.membership.domain.enums.BenefitType;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Unlocks access to exclusive, member-only deals/coupons. This is a "perk" benefit: it does not
 * alter the cart total directly but advertises coupons the member becomes eligible to use.
 */
public final class ExclusiveDealsBenefit implements Benefit {

    private final Set<String> coupons;

    public ExclusiveDealsBenefit(Set<String> coupons) {
        this.coupons = coupons == null
                ? Collections.emptySet()
                : Collections.unmodifiableSet(new LinkedHashSet<>(coupons));
    }

    @Override
    public BenefitType type() {
        return BenefitType.EXCLUSIVE_DEALS;
    }

    @Override
    public String describe() {
        return coupons.isEmpty()
                ? "Access to exclusive member-only deals"
                : "Exclusive member-only coupons: " + coupons;
    }

    @Override
    public void apply(CheckoutContext context, CheckoutQuote.Builder quote) {
        quote.unlockPerk("Exclusive deals")
                .recordApplied(describe());
    }

    public Set<String> getCoupons() {
        return coupons;
    }
}
