package com.firstclub.membership.domain.subscription;

import com.firstclub.membership.domain.enums.SubscriptionStatus;

import java.time.Instant;

/** Newly created, awaiting activation. May be activated or cancelled. */
final class PendingState implements SubscriptionState {

    @Override
    public SubscriptionStatus status() {
        return SubscriptionStatus.PENDING_ACTIVATION;
    }

    @Override
    public void activate(Subscription subscription, Instant when) {
        subscription.moveToState(SubscriptionStates.ACTIVE, when);
    }

    @Override
    public void cancel(Subscription subscription, Instant when) {
        subscription.moveToState(SubscriptionStates.CANCELLED, when);
    }
}
