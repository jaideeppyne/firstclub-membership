package com.firstclub.membership.domain.tier;

import java.util.Objects;

/** Composite specification satisfied when the wrapped operand is <em>not</em> satisfied. */
public final class NotSpecification implements TierEligibilitySpecification {

    private final TierEligibilitySpecification spec;

    public NotSpecification(TierEligibilitySpecification spec) {
        this.spec = Objects.requireNonNull(spec, "spec");
    }

    @Override
    public boolean isSatisfiedBy(UserActivitySnapshot activity) {
        return !spec.isSatisfiedBy(activity);
    }

    @Override
    public String describe() {
        return "NOT " + spec.describe();
    }
}
