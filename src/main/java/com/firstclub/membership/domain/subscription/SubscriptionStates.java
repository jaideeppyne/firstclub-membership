package com.firstclub.membership.domain.subscription;

import com.firstclub.membership.domain.enums.SubscriptionStatus;

/**
 * Registry of the (stateless, shareable) {@link SubscriptionState} singletons, plus a mapping
 * from a persisted {@link SubscriptionStatus} back to its behavioural state. Centralising this
 * lookup means the entity can be rehydrated from storage and immediately behave correctly.
 */
public final class SubscriptionStates {

    public static final SubscriptionState PENDING = new PendingState();
    public static final SubscriptionState ACTIVE = new ActiveState();
    public static final SubscriptionState CANCELLED = new CancelledState();
    public static final SubscriptionState EXPIRED = new ExpiredState();

    private SubscriptionStates() {
    }

    public static SubscriptionState forStatus(SubscriptionStatus status) {
        switch (status) {
            case PENDING_ACTIVATION:
                return PENDING;
            case ACTIVE:
                return ACTIVE;
            case CANCELLED:
                return CANCELLED;
            case EXPIRED:
                return EXPIRED;
            default:
                throw new IllegalArgumentException("Unknown status: " + status);
        }
    }
}
