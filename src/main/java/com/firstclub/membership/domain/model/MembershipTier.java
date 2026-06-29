package com.firstclub.membership.domain.model;

import com.firstclub.membership.common.exception.ValidationException;
import com.firstclub.membership.domain.benefit.Benefit;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.tier.TierEligibilitySpecification;
import com.firstclub.membership.domain.tier.UserActivitySnapshot;
import com.firstclub.membership.domain.vo.Money;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A configurable membership tier: its level, base monthly price, the perks it unlocks, and the
 * activity-based criteria that qualify a member for it.
 *
 * <p>Everything that makes a tier "a tier" is data on this object — benefits (a list of
 * {@link Benefit} strategies) and an eligibility {@link TierEligibilitySpecification}. New tiers
 * or changed perks/criteria are therefore a configuration change (see the catalog seeding),
 * not a code change.</p>
 */
public final class MembershipTier {

    private final TierLevel level;
    private final String displayName;
    private final Money monthlyPrice;
    private final List<Benefit> benefits;
    private final TierEligibilitySpecification eligibility;

    private MembershipTier(Builder b) {
        this.level = b.level;
        this.displayName = b.displayName;
        this.monthlyPrice = b.monthlyPrice;
        this.benefits = Collections.unmodifiableList(new ArrayList<>(b.benefits));
        this.eligibility = b.eligibility;
    }

    /** Whether the given activity qualifies a user for this tier. */
    public boolean qualifies(UserActivitySnapshot activity) {
        return eligibility.isSatisfiedBy(activity);
    }

    public TierLevel getLevel() {
        return level;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Money getMonthlyPrice() {
        return monthlyPrice;
    }

    public List<Benefit> getBenefits() {
        return benefits;
    }

    public TierEligibilitySpecification getEligibility() {
        return eligibility;
    }

    public static Builder builder(TierLevel level) {
        return new Builder(level);
    }

    public static final class Builder {
        private final TierLevel level;
        private String displayName;
        private Money monthlyPrice;
        private final List<Benefit> benefits = new ArrayList<>();
        private TierEligibilitySpecification eligibility;

        private Builder(TierLevel level) {
            this.level = Objects.requireNonNull(level, "level");
            this.displayName = level.getDisplayName();
        }

        public Builder displayName(String displayName) {
            this.displayName = displayName;
            return this;
        }

        public Builder monthlyPrice(Money monthlyPrice) {
            this.monthlyPrice = monthlyPrice;
            return this;
        }

        public Builder benefit(Benefit benefit) {
            if (benefit != null) {
                this.benefits.add(benefit);
            }
            return this;
        }

        public Builder eligibility(TierEligibilitySpecification eligibility) {
            this.eligibility = eligibility;
            return this;
        }

        public MembershipTier build() {
            if (monthlyPrice == null || monthlyPrice.isNegative()) {
                throw new ValidationException("Tier monthlyPrice must be non-negative");
            }
            Objects.requireNonNull(eligibility, "tier eligibility specification");
            return new MembershipTier(this);
        }
    }
}
