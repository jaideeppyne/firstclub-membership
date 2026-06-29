package com.firstclub.membership.domain.event;

import java.time.Instant;

/** Published when a membership lapses because its paid period ended without renewal. */
public final class SubscriptionExpiredEvent extends AbstractDomainEvent {

    public SubscriptionExpiredEvent(String userId, String subscriptionId, Instant occurredAt) {
        super(userId, subscriptionId, occurredAt);
    }

    @Override
    public String summary() {
        return "Subscription expired";
    }
}
