package com.firstclub.membership.domain.benefit;

import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.domain.vo.Percentage;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Grants an extra percentage discount. When {@code eligibleCategories} is empty the discount
 * applies to the whole cart; otherwise it applies only to lines in those categories — directly
 * modelling "extra X% discount on selected items or categories".
 */
public final class PercentageDiscountBenefit implements Benefit {

    private final Percentage rate;
    private final Set<String> eligibleCategories;

    public PercentageDiscountBenefit(Percentage rate, Set<String> eligibleCategories) {
        this.rate = Objects.requireNonNull(rate, "rate");
        this.eligibleCategories = eligibleCategories == null
                ? Collections.emptySet()
                : Collections.unmodifiableSet(new LinkedHashSet<>(eligibleCategories));
    }

    @Override
    public BenefitType type() {
        return BenefitType.PERCENTAGE_DISCOUNT;
    }

    @Override
    public String describe() {
        String scope = eligibleCategories.isEmpty()
                ? "all items"
                : "categories " + eligibleCategories;
        return "Extra " + rate + " off on " + scope;
    }

    @Override
    public void apply(CheckoutContext context, CheckoutQuote.Builder quote) {
        Money eligibleBase = context.getCart().subtotalForCategories(eligibleCategories);
        Money discount = rate.discountOn(eligibleBase);
        if (discount.isPositive()) {
            quote.addDiscount(discount)
                    .unlockPerk("Member discount " + rate)
                    .recordApplied(describe() + " (-" + discount + ")");
        }
    }

    public Percentage getRate() {
        return rate;
    }

    public Set<String> getEligibleCategories() {
        return eligibleCategories;
    }
}
