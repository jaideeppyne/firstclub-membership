package com.firstclub.membership.domain.tier;

/**
 * A specification that everyone satisfies — used as the entry-tier criterion so that the base
 * tier (Silver) is always attainable.
 */
public final class AlwaysSatisfiedSpecification implements TierEligibilitySpecification {

    @Override
    public boolean isSatisfiedBy(UserActivitySnapshot activity) {
        return true;
    }

    @Override
    public String describe() {
        return "open to all members";
    }
}
