package com.firstclub.membership.domain.event;

import com.firstclub.membership.domain.enums.TierChangeReason;
import com.firstclub.membership.domain.enums.TierLevel;

import java.time.Instant;

/** Published whenever a subscription's tier changes (upgrade, downgrade or auto-qualification). */
public final class TierChangedEvent extends AbstractDomainEvent {

    private final TierLevel from;
    private final TierLevel to;
    private final TierChangeReason reason;

    public TierChangedEvent(String userId, String subscriptionId, TierLevel from, TierLevel to,
                            TierChangeReason reason, Instant occurredAt) {
        super(userId, subscriptionId, occurredAt);
        this.from = from;
        this.to = to;
        this.reason = reason;
    }

    public TierLevel getFrom() {
        return from;
    }

    public TierLevel getTo() {
        return to;
    }

    public TierChangeReason getReason() {
        return reason;
    }

    @Override
    public String summary() {
        return "Tier " + from + " -> " + to + " (" + reason + ")";
    }
}
