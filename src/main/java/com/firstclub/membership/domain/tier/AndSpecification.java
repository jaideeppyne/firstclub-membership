package com.firstclub.membership.domain.tier;

import java.util.Objects;

/** Composite specification satisfied only when <em>both</em> operands are satisfied. */
public final class AndSpecification implements TierEligibilitySpecification {

    private final TierEligibilitySpecification left;
    private final TierEligibilitySpecification right;

    public AndSpecification(TierEligibilitySpecification left, TierEligibilitySpecification right) {
        this.left = Objects.requireNonNull(left, "left");
        this.right = Objects.requireNonNull(right, "right");
    }

    @Override
    public boolean isSatisfiedBy(UserActivitySnapshot activity) {
        return left.isSatisfiedBy(activity) && right.isSatisfiedBy(activity);
    }

    @Override
    public String describe() {
        return "(" + left.describe() + " AND " + right.describe() + ")";
    }
}
