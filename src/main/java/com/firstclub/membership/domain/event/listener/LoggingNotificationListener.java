package com.firstclub.membership.domain.event.listener;

import com.firstclub.membership.domain.event.DomainEvent;
import com.firstclub.membership.domain.event.DomainEventListener;

import java.util.logging.Logger;

/**
 * Stand-in for a notification channel (email/SMS/push). In a real system this would enqueue a
 * message; here it simply logs, demonstrating that new reactions to events can be added without
 * touching the services that publish them.
 */
public final class LoggingNotificationListener implements DomainEventListener {

    private static final Logger LOG = Logger.getLogger(LoggingNotificationListener.class.getName());

    @Override
    public void onEvent(DomainEvent event) {
        LOG.info("[notify] user=" + event.userId() + " :: " + event.summary());
    }
}
