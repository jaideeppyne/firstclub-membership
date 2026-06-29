package com.firstclub.membership.domain.tier;

import com.firstclub.membership.domain.enums.Cohort;
import com.firstclub.membership.domain.vo.DateRange;
import com.firstclub.membership.domain.vo.Money;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * An immutable, point-in-time aggregation of a user's order activity over a rolling window,
 * plus the cohorts they belong to. This is the single input against which tier-qualification
 * {@link TierEligibilitySpecification}s are evaluated, decoupling the rules from how the
 * underlying data is sourced or stored.
 */
public final class UserActivitySnapshot {

    private final String userId;
    private final int orderCount;
    private final Money totalSpend;
    private final Set<Cohort> cohorts;
    private final DateRange window;

    private UserActivitySnapshot(Builder b) {
        this.userId = b.userId;
        this.orderCount = b.orderCount;
        this.totalSpend = b.totalSpend;
        this.cohorts = b.cohorts.isEmpty()
                ? Collections.emptySet()
                : Collections.unmodifiableSet(EnumSet.copyOf(b.cohorts));
        this.window = b.window;
    }

    public String getUserId() {
        return userId;
    }

    public int getOrderCount() {
        return orderCount;
    }

    public Money getTotalSpend() {
        return totalSpend;
    }

    public Set<Cohort> getCohorts() {
        return cohorts;
    }

    public DateRange getWindow() {
        return window;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String userId;
        private int orderCount;
        private Money totalSpend = Money.zero();
        private final Set<Cohort> cohorts = EnumSet.noneOf(Cohort.class);
        private DateRange window;

        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public Builder orderCount(int orderCount) {
            this.orderCount = orderCount;
            return this;
        }

        public Builder totalSpend(Money totalSpend) {
            this.totalSpend = totalSpend;
            return this;
        }

        public Builder cohorts(Set<Cohort> cohorts) {
            if (cohorts != null) {
                this.cohorts.addAll(cohorts);
            }
            return this;
        }

        public Builder window(DateRange window) {
            this.window = window;
            return this;
        }

        public UserActivitySnapshot build() {
            Objects.requireNonNull(userId, "userId");
            Objects.requireNonNull(totalSpend, "totalSpend");
            return new UserActivitySnapshot(this);
        }
    }
}
