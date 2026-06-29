package com.firstclub.membership.domain.enums;

/**
 * Lifecycle states of a {@code Subscription}. The legal transitions between these states
 * are enforced by the State pattern implementation in
 * {@code com.firstclub.membership.domain.state}, not by scattered if/else checks.
 */
public enum SubscriptionStatus {

    /** Created but not yet activated (e.g. awaiting payment confirmation). */
    PENDING_ACTIVATION,

    /** Live and within its paid period. */
    ACTIVE,

    /** Explicitly cancelled by the member; terminal. */
    CANCELLED,

    /** Reached its expiry instant without renewal; may be renewed back to ACTIVE. */
    EXPIRED
}
