package com.firstclub.membership.service;

import com.firstclub.membership.common.exception.EntityNotFoundException;
import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.model.MembershipTier;
import com.firstclub.membership.domain.pricing.PriceQuote;
import com.firstclub.membership.domain.pricing.PricingStrategy;
import com.firstclub.membership.repository.MembershipTierRepository;

import java.util.Objects;

/**
 * Thin application service over the {@link PricingStrategy}. Resolves the tier and delegates the
 * actual computation to the (swappable) strategy, so the rest of the app prices memberships
 * through one place.
 */
public final class PricingService {

    private final MembershipTierRepository tierRepository;
    private final PricingStrategy pricingStrategy;

    public PricingService(MembershipTierRepository tierRepository, PricingStrategy pricingStrategy) {
        this.tierRepository = Objects.requireNonNull(tierRepository);
        this.pricingStrategy = Objects.requireNonNull(pricingStrategy);
    }

    public PriceQuote quote(TierLevel level, BillingCycle billingCycle) {
        MembershipTier tier = tierRepository.findByLevel(level)
                .orElseThrow(() -> new EntityNotFoundException("MembershipTier", level));
        return pricingStrategy.priceFor(tier, billingCycle);
    }

    public PriceQuote quote(MembershipTier tier, BillingCycle billingCycle) {
        return pricingStrategy.priceFor(tier, billingCycle);
    }
}
