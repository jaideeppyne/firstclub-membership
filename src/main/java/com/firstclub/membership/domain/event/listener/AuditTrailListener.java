package com.firstclub.membership.domain.event.listener;

import com.firstclub.membership.domain.event.DomainEvent;
import com.firstclub.membership.domain.event.DomainEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Records every domain event into an in-memory, per-user audit trail. Doubles as the query model
 * behind the "membership events" API. Backed by concurrent collections so it can ingest events
 * from many threads safely.
 */
public final class AuditTrailListener implements DomainEventListener {

    private final ConcurrentMap<String, List<DomainEvent>> trailByUser = new ConcurrentHashMap<>();

    @Override
    public void onEvent(DomainEvent event) {
        trailByUser
                .computeIfAbsent(event.userId(), u -> new CopyOnWriteArrayList<>())
                .add(event);
    }

    /** Chronological audit trail for a single user (a snapshot copy). */
    public List<DomainEvent> eventsFor(String userId) {
        return new ArrayList<>(trailByUser.getOrDefault(userId, new CopyOnWriteArrayList<>()));
    }
}
