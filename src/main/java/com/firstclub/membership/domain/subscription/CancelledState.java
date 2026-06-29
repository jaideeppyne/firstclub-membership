package com.firstclub.membership.domain.subscription;

import com.firstclub.membership.domain.enums.SubscriptionStatus;

/** Terminal state: a cancelled membership permits no further transitions. */
final class CancelledState implements SubscriptionState {

    @Override
    public SubscriptionStatus status() {
        return SubscriptionStatus.CANCELLED;
    }
}
