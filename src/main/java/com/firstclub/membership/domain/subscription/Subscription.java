package com.firstclub.membership.domain.subscription;

import com.firstclub.membership.common.exception.ValidationException;
import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierChangeReason;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.vo.DateRange;
import com.firstclub.membership.domain.vo.Money;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * The membership <b>aggregate root</b>: a user's subscription to a plan at a tier, with its own
 * lifecycle, tier history, and validity period.
 *
 * <p>Lifecycle behaviour is delegated to a {@link SubscriptionState} (State pattern) so the
 * entity never performs ad-hoc status checks. Mutation is funnelled through package-private
 * methods that only the state objects call, keeping transitions valid-by-construction.</p>
 *
 * <p>The entity carries a {@code version} for optimistic concurrency control and supports
 * {@link #copy()} so repositories can hand out defensive copies and detect concurrent writes.</p>
 */
public final class Subscription {

    private final String id;
    private final String userId;
    private final String planId;
    private final BillingCycle billingCycle;
    private final Instant createdAt;

    private TierLevel tier;
    private Money pricePaid;
    private DateRange period;
    private SubscriptionStatus status;
    private boolean autoRenew;
    private long version;
    private Instant updatedAt;
    private final List<TierChange> tierHistory;

    // Behavioural state, resolved from {@link #status}; never persisted directly.
    private transient SubscriptionState state;

    private Subscription(String id, String userId, String planId, BillingCycle billingCycle,
                         TierLevel tier, Money pricePaid, DateRange period, SubscriptionStatus status,
                         boolean autoRenew, long version, Instant createdAt, Instant updatedAt,
                         List<TierChange> tierHistory) {
        this.id = id;
        this.userId = userId;
        this.planId = planId;
        this.billingCycle = billingCycle;
        this.tier = tier;
        this.pricePaid = pricePaid;
        this.period = period;
        this.status = status;
        this.autoRenew = autoRenew;
        this.version = version;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.tierHistory = new ArrayList<>(tierHistory);
        this.state = SubscriptionStates.forStatus(status);
    }

    // ----------------------------------------------------------------------
    // Behaviour (delegated to the current state)
    // ----------------------------------------------------------------------

    public void activate(Instant when) {
        state.activate(this, when);
    }

    public void cancel(Instant when) {
        state.cancel(this, when);
    }

    public void renew(DateRange newPeriod, Money pricePaid, Instant when) {
        state.renew(this, newPeriod, pricePaid, when);
    }

    public void changeTier(TierLevel newTier, TierChangeReason reason, Instant when) {
        state.changeTier(this, newTier, reason, when);
    }

    public void expire(Instant when) {
        state.expire(this, when);
    }

    /**
     * Lazily transition to EXPIRED when the paid period has elapsed. Safe to call repeatedly;
     * returns {@code true} only on the transition.
     */
    public boolean expireIfDue(Instant now) {
        if (status == SubscriptionStatus.ACTIVE && period.isExpiredAt(now)) {
            expire(now);
            return true;
        }
        return false;
    }

    public void setAutoRenew(boolean autoRenew, Instant when) {
        this.autoRenew = autoRenew;
        touch(when);
    }

    // ----------------------------------------------------------------------
    // Package-private mutators — only the SubscriptionState objects call these.
    // ----------------------------------------------------------------------

    void moveToState(SubscriptionState newState, Instant when) {
        this.state = newState;
        this.status = newState.status();
        touch(when);
    }

    void replacePeriod(DateRange newPeriod) {
        this.period = Objects.requireNonNull(newPeriod, "newPeriod");
    }

    void replacePrice(Money newPrice) {
        this.pricePaid = Objects.requireNonNull(newPrice, "newPrice");
    }

    void recordTierChange(TierLevel newTier, TierChangeReason reason, Instant when) {
        this.tierHistory.add(new TierChange(this.tier, newTier, reason, when));
        this.tier = newTier;
        touch(when);
    }

    void touch(Instant when) {
        this.updatedAt = when;
    }

    // ----------------------------------------------------------------------
    // Concurrency / persistence support
    // ----------------------------------------------------------------------

    /** Infrastructure hook: repositories bump the version on each successful persist. */
    public void incrementVersion() {
        this.version++;
    }

    /** A deep, independent copy — repositories hand these out to prevent shared-state leaks. */
    public Subscription copy() {
        return new Subscription(id, userId, planId, billingCycle, tier, pricePaid, period, status,
                autoRenew, version, createdAt, updatedAt, tierHistory);
    }

    // ----------------------------------------------------------------------
    // Queries
    // ----------------------------------------------------------------------

    public boolean isActive() {
        return status == SubscriptionStatus.ACTIVE;
    }

    public boolean isExpiredAt(Instant now) {
        return period.isExpiredAt(now);
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getPlanId() {
        return planId;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public TierLevel getTier() {
        return tier;
    }

    public Money getPricePaid() {
        return pricePaid;
    }

    public DateRange getPeriod() {
        return period;
    }

    public Instant getExpiresAt() {
        return period.getEnd();
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public boolean isAutoRenew() {
        return autoRenew;
    }

    public long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public List<TierChange> getTierHistory() {
        return Collections.unmodifiableList(tierHistory);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String id;
        private String userId;
        private String planId;
        private BillingCycle billingCycle;
        private TierLevel tier;
        private Money pricePaid;
        private DateRange period;
        private boolean autoRenew = true;
        private Instant createdAt = Instant.now();

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public Builder planId(String planId) {
            this.planId = planId;
            return this;
        }

        public Builder billingCycle(BillingCycle billingCycle) {
            this.billingCycle = billingCycle;
            return this;
        }

        public Builder tier(TierLevel tier) {
            this.tier = tier;
            return this;
        }

        public Builder pricePaid(Money pricePaid) {
            this.pricePaid = pricePaid;
            return this;
        }

        public Builder period(DateRange period) {
            this.period = period;
            return this;
        }

        public Builder autoRenew(boolean autoRenew) {
            this.autoRenew = autoRenew;
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        /** Builds a subscription in PENDING_ACTIVATION, with the initial tier assignment recorded. */
        public Subscription build() {
            if (id == null || id.trim().isEmpty()) {
                throw new ValidationException("Subscription id is required");
            }
            if (userId == null || userId.trim().isEmpty()) {
                throw new ValidationException("Subscription userId is required");
            }
            Objects.requireNonNull(planId, "planId");
            Objects.requireNonNull(billingCycle, "billingCycle");
            Objects.requireNonNull(tier, "tier");
            Objects.requireNonNull(pricePaid, "pricePaid");
            Objects.requireNonNull(period, "period");

            List<TierChange> history = new ArrayList<>();
            history.add(new TierChange(null, tier, TierChangeReason.INITIAL, createdAt));

            return new Subscription(id, userId, planId, billingCycle, tier, pricePaid, period,
                    SubscriptionStatus.PENDING_ACTIVATION, autoRenew, 0L, createdAt, createdAt, history);
        }
    }
}
