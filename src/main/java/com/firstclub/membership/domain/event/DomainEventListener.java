package com.firstclub.membership.domain.event;

/**
 * A reactor to domain events (the <b>Observer</b>). Implementations must be self-contained and
 * tolerant — the publisher isolates listener failures so one misbehaving listener cannot break
 * the others or the originating business operation.
 */
public interface DomainEventListener {
    void onEvent(DomainEvent event);
}
