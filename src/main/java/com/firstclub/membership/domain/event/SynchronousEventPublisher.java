package com.firstclub.membership.domain.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * A simple, thread-safe synchronous publisher.
 *
 * <p>Listeners are held in a {@link CopyOnWriteArrayList}, so registration and dispatch can occur
 * concurrently without locking and without {@code ConcurrentModificationException}. Each
 * listener invocation is wrapped in a try/catch so a faulty listener is logged and skipped
 * rather than aborting the publish (and therefore the business transaction that triggered it).</p>
 */
public final class SynchronousEventPublisher implements DomainEventPublisher {

    private static final Logger LOG = Logger.getLogger(SynchronousEventPublisher.class.getName());

    private final List<DomainEventListener> listeners = new CopyOnWriteArrayList<>();

    @Override
    public void register(DomainEventListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    @Override
    public void publish(DomainEvent event) {
        if (event == null) {
            return;
        }
        for (DomainEventListener listener : listeners) {
            try {
                listener.onEvent(event);
            } catch (RuntimeException ex) {
                LOG.log(Level.WARNING,
                        "Listener " + listener.getClass().getSimpleName()
                                + " failed handling " + event.type(), ex);
            }
        }
    }
}
