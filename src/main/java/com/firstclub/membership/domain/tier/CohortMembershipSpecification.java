package com.firstclub.membership.domain.tier;

import com.firstclub.membership.domain.enums.Cohort;

import java.util.Objects;

/** Satisfied when the user belongs to a specific {@link Cohort} (e.g. VIP partners). */
public final class CohortMembershipSpecification implements TierEligibilitySpecification {

    private final Cohort cohort;

    public CohortMembershipSpecification(Cohort cohort) {
        this.cohort = Objects.requireNonNull(cohort, "cohort");
    }

    @Override
    public boolean isSatisfiedBy(UserActivitySnapshot activity) {
        return activity.getCohorts().contains(cohort);
    }

    @Override
    public String describe() {
        return "member of cohort " + cohort;
    }
}
