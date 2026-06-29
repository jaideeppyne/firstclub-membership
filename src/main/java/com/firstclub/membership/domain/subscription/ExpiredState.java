package com.firstclub.membership.domain.subscription;

import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.vo.DateRange;
import com.firstclub.membership.domain.vo.Money;

import java.time.Instant;

/** Lapsed membership. Can be renewed back to active, or explicitly cancelled. */
final class ExpiredState implements SubscriptionState {

    @Override
    public SubscriptionStatus status() {
        return SubscriptionStatus.EXPIRED;
    }

    @Override
    public void renew(Subscription subscription, DateRange newPeriod, Money pricePaid, Instant when) {
        subscription.replacePeriod(newPeriod);
        subscription.replacePrice(pricePaid);
        subscription.moveToState(SubscriptionStates.ACTIVE, when);
    }

    @Override
    public void cancel(Subscription subscription, Instant when) {
        subscription.moveToState(SubscriptionStates.CANCELLED, when);
    }
}
