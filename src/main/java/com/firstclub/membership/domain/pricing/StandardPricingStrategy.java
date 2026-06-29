package com.firstclub.membership.domain.pricing;

import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.model.MembershipTier;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.domain.vo.Percentage;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Default pricing: list price is the tier's monthly price multiplied by the number of months in
 * the cycle, then a configurable "commitment discount" rewards longer cycles (e.g. yearly is
 * cheaper per month than monthly).
 *
 * <p>The discount table is injected (sourced from configuration), keeping the rule configurable
 * without code changes. The strategy is immutable and therefore thread-safe.</p>
 */
public final class StandardPricingStrategy implements PricingStrategy {

    private final Map<BillingCycle, Percentage> commitmentDiscounts;

    public StandardPricingStrategy(Map<BillingCycle, Percentage> commitmentDiscounts) {
        Objects.requireNonNull(commitmentDiscounts, "commitmentDiscounts");
        this.commitmentDiscounts = new EnumMap<>(commitmentDiscounts);
    }

    @Override
    public PriceQuote priceFor(MembershipTier tier, BillingCycle billingCycle) {
        Objects.requireNonNull(tier, "tier");
        Objects.requireNonNull(billingCycle, "billingCycle");

        Money listPrice = tier.getMonthlyPrice().multiply(billingCycle.getMonths());
        Percentage discountRate = commitmentDiscounts.getOrDefault(billingCycle, Percentage.zero());
        Money discount = discountRate.discountOn(listPrice);
        Money payable = listPrice.subtract(discount);

        return new PriceQuote(tier.getLevel(), billingCycle, listPrice, discountRate, discount, payable);
    }
}
