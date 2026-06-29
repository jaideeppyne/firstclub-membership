package com.firstclub.membership.domain.tier;

import com.firstclub.membership.domain.enums.Cohort;
import com.firstclub.membership.domain.vo.DateRange;
import com.firstclub.membership.domain.vo.Money;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TierSpecificationTest {

    private UserActivitySnapshot activity(int orders, double spend, Cohort... cohorts) {
        return UserActivitySnapshot.builder()
                .userId("u")
                .orderCount(orders)
                .totalSpend(Money.of(spend))
                .cohorts(cohorts.length == 0 ? EnumSet.noneOf(Cohort.class) : EnumSet.copyOf(java.util.Arrays.asList(cohorts)))
                .window(DateRange.of(Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-02-01T00:00:00Z")))
                .build();
    }

    @Test
    void minOrdersAndMinSpendCompose() {
        TierEligibilitySpecification spec = TierSpecifications.minOrders(5)
                .and(TierSpecifications.minSpend(Money.of(5000)));

        assertTrue(spec.isSatisfiedBy(activity(6, 6000)));
        assertFalse(spec.isSatisfiedBy(activity(6, 4000)));   // spend too low
        assertFalse(spec.isSatisfiedBy(activity(4, 9000)));   // too few orders
    }

    @Test
    void cohortProvidesAlternativeQualification() {
        TierEligibilitySpecification spec = TierSpecifications.minOrders(10)
                .and(TierSpecifications.minSpend(Money.of(20000)))
                .or(TierSpecifications.inCohort(Cohort.VIP_PARTNER));

        assertTrue(spec.isSatisfiedBy(activity(0, 0, Cohort.VIP_PARTNER)));
        assertFalse(spec.isSatisfiedBy(activity(2, 100)));
    }

    @Test
    void anyMemberAlwaysQualifiesAndNegateInverts() {
        assertTrue(TierSpecifications.anyMember().isSatisfiedBy(activity(0, 0)));
        assertFalse(TierSpecifications.anyMember().negate().isSatisfiedBy(activity(0, 0)));
    }
}
