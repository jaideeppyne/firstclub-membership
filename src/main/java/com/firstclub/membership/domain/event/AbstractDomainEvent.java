package com.firstclub.membership.domain.event;

import java.time.Instant;

/** Common fields for domain events: when it happened and which user/subscription it concerns. */
abstract class AbstractDomainEvent implements DomainEvent {

    private final Instant occurredAt;
    private final String userId;
    private final String subscriptionId;

    protected AbstractDomainEvent(String userId, String subscriptionId, Instant occurredAt) {
        this.userId = userId;
        this.subscriptionId = subscriptionId;
        this.occurredAt = occurredAt;
    }

    @Override
    public Instant occurredAt() {
        return occurredAt;
    }

    @Override
    public String userId() {
        return userId;
    }

    @Override
    public String subscriptionId() {
        return subscriptionId;
    }
}
