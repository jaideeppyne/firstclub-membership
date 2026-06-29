package com.firstclub.membership.domain.tier;

/**
 * The <b>Specification</b> abstraction for tier qualification. A specification answers a single
 * yes/no question — "does this user's activity satisfy the rule?" — and can be freely composed
 * with {@code and}/{@code or}/{@code not} into arbitrarily rich criteria.
 *
 * <p>This is what makes tier criteria <em>configurable</em>: a tier's eligibility is just a tree
 * of specifications assembled at configuration time (e.g. "≥ 5 orders AND ≥ ₹5,000 spent, OR is
 * a VIP partner"), with no bespoke if/else logic anywhere in the services.</p>
 */
public interface TierEligibilitySpecification {

    boolean isSatisfiedBy(UserActivitySnapshot activity);

    /** Human-readable description of the rule, used for API responses and audit. */
    String describe();

    default TierEligibilitySpecification and(TierEligibilitySpecification other) {
        return new AndSpecification(this, other);
    }

    default TierEligibilitySpecification or(TierEligibilitySpecification other) {
        return new OrSpecification(this, other);
    }

    default TierEligibilitySpecification negate() {
        return new NotSpecification(this);
    }
}
