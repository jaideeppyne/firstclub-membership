package com.firstclub.membership.domain.tier;

import com.firstclub.membership.domain.vo.Money;

import java.util.Objects;

/** Satisfied when total spend within the activity window is at least {@code minSpend}. */
public final class MinMonthlySpendSpecification implements TierEligibilitySpecification {

    private final Money minSpend;

    public MinMonthlySpendSpecification(Money minSpend) {
        this.minSpend = Objects.requireNonNull(minSpend, "minSpend");
    }

    @Override
    public boolean isSatisfiedBy(UserActivitySnapshot activity) {
        return activity.getTotalSpend().isGreaterThanOrEqualTo(minSpend);
    }

    @Override
    public String describe() {
        return "at least " + minSpend + " spent in window";
    }
}
