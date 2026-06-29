package com.firstclub.membership.domain.pricing;

import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.model.MembershipTier;

/**
 * <b>Strategy</b> for computing the price of a membership. Decoupling pricing behind this
 * interface means promotional pricing, regional pricing, or coupon-aware pricing can be
 * introduced as alternative implementations without touching the subscription flow.
 */
public interface PricingStrategy {

    /** Price the given tier for the given billing cycle. */
    PriceQuote priceFor(MembershipTier tier, BillingCycle billingCycle);
}
