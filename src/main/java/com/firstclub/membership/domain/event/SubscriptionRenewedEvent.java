package com.firstclub.membership.domain.event;

import java.time.Instant;

/** Published when a membership is renewed/extended. */
public final class SubscriptionRenewedEvent extends AbstractDomainEvent {

    private final Instant newExpiry;

    public SubscriptionRenewedEvent(String userId, String subscriptionId, Instant newExpiry,
                                    Instant occurredAt) {
        super(userId, subscriptionId, occurredAt);
        this.newExpiry = newExpiry;
    }

    public Instant getNewExpiry() {
        return newExpiry;
    }

    @Override
    public String summary() {
        return "Renewed; now expires at " + newExpiry;
    }
}
