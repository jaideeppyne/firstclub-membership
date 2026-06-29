package com.firstclub.membership.domain.pricing;

import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.domain.vo.Percentage;

/**
 * Immutable result of pricing a (tier, billing-cycle) combination: the undiscounted list price,
 * the commitment discount applied for longer cycles, and the final payable amount.
 */
public final class PriceQuote {

    private final TierLevel tier;
    private final BillingCycle billingCycle;
    private final Money listPrice;
    private final Percentage commitmentDiscountRate;
    private final Money commitmentDiscount;
    private final Money payable;

    public PriceQuote(TierLevel tier,
                      BillingCycle billingCycle,
                      Money listPrice,
                      Percentage commitmentDiscountRate,
                      Money commitmentDiscount,
                      Money payable) {
        this.tier = tier;
        this.billingCycle = billingCycle;
        this.listPrice = listPrice;
        this.commitmentDiscountRate = commitmentDiscountRate;
        this.commitmentDiscount = commitmentDiscount;
        this.payable = payable;
    }

    public TierLevel getTier() {
        return tier;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public Money getListPrice() {
        return listPrice;
    }

    public Percentage getCommitmentDiscountRate() {
        return commitmentDiscountRate;
    }

    public Money getCommitmentDiscount() {
        return commitmentDiscount;
    }

    public Money getPayable() {
        return payable;
    }
}
