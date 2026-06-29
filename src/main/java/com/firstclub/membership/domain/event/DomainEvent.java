package com.firstclub.membership.domain.event;

import java.time.Instant;

/**
 * Marker contract for something noteworthy that happened in the membership domain. Events are
 * the backbone of the <b>Observer</b> pattern used here: services publish them, and any number
 * of listeners (audit, notifications, analytics, ...) react — completely decoupled from one
 * another and from the services.
 */
public interface DomainEvent {

    Instant occurredAt();

    String userId();

    String subscriptionId();

    /** Short event type name, e.g. {@code TierChangedEvent}. */
    default String type() {
        return getClass().getSimpleName();
    }

    /** Human-readable, audit-friendly summary of what happened. */
    String summary();
}
