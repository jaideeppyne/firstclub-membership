package com.firstclub.membership.domain.event;

import java.time.Instant;

/** Published when a member cancels their subscription. */
public final class SubscriptionCancelledEvent extends AbstractDomainEvent {

    public SubscriptionCancelledEvent(String userId, String subscriptionId, Instant occurredAt) {
        super(userId, subscriptionId, occurredAt);
    }

    @Override
    public String summary() {
        return "Subscription cancelled";
    }
}
