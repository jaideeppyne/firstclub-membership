package com.firstclub.membership.domain.tier;

import com.firstclub.membership.domain.enums.Cohort;
import com.firstclub.membership.domain.vo.Money;

/**
 * Static factory of readable specification builders. Lets tier configuration read almost like
 * English, e.g.:
 *
 * <pre>{@code
 * minOrders(5).and(minSpend(Money.of(5000))).or(inCohort(Cohort.VIP_PARTNER))
 * }</pre>
 */
public final class TierSpecifications {

    private TierSpecifications() {
    }

    public static TierEligibilitySpecification minOrders(int count) {
        return new MinOrderCountSpecification(count);
    }

    public static TierEligibilitySpecification minSpend(Money amount) {
        return new MinMonthlySpendSpecification(amount);
    }

    public static TierEligibilitySpecification inCohort(Cohort cohort) {
        return new CohortMembershipSpecification(cohort);
    }

    public static TierEligibilitySpecification anyMember() {
        return new AlwaysSatisfiedSpecification();
    }
}
