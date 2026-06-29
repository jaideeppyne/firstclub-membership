package com.firstclub.membership.domain.subscription;

import com.firstclub.membership.domain.enums.TierChangeReason;
import com.firstclub.membership.domain.enums.TierLevel;

import java.time.Instant;

/** Immutable audit record of a single tier transition on a subscription. */
public final class TierChange {

    private final TierLevel from;   // null for the INITIAL assignment
    private final TierLevel to;
    private final TierChangeReason reason;
    private final Instant at;

    public TierChange(TierLevel from, TierLevel to, TierChangeReason reason, Instant at) {
        this.from = from;
        this.to = to;
        this.reason = reason;
        this.at = at;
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

    public Instant getAt() {
        return at;
    }

    @Override
    public String toString() {
        return (from == null ? "-" : from) + " -> " + to + " (" + reason + " @ " + at + ")";
    }
}
