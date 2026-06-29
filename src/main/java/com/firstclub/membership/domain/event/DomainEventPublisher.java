package com.firstclub.membership.domain.event;

/** The subject side of the Observer pattern: registers listeners and dispatches events to them. */
public interface DomainEventPublisher {

    void register(DomainEventListener listener);

    void publish(DomainEvent event);
}
