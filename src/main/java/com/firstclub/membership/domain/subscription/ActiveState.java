package com.firstclub.membership.domain.subscription;

import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierChangeReason;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.vo.DateRange;
import com.firstclub.membership.domain.vo.Money;

import java.time.Instant;

/** Live membership. Supports tier changes, renewal, cancellation and expiry. */
final class ActiveState implements SubscriptionState {

    @Override
    public SubscriptionStatus status() {
        return SubscriptionStatus.ACTIVE;
    }

    @Override
    public void cancel(Subscription subscription, Instant when) {
        subscription.moveToState(SubscriptionStates.CANCELLED, when);
    }

    @Override
    public void changeTier(Subscription subscription, TierLevel newTier, TierChangeReason reason, Instant when) {
        subscription.recordTierChange(newTier, reason, when);
    }

    @Override
    public void renew(Subscription subscription, DateRange newPeriod, Money pricePaid, Instant when) {
        subscription.replacePeriod(newPeriod);
        subscription.replacePrice(pricePaid);
        subscription.touch(when);
    }

    @Override
    public void expire(Subscription subscription, Instant when) {
        subscription.moveToState(SubscriptionStates.EXPIRED, when);
    }
}
