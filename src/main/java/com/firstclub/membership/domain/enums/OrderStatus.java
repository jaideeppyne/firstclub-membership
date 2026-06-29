package com.firstclub.membership.domain.enums;

/**
 * Status of a shopping order. Only orders that "count" (i.e. were not cancelled) contribute
 * to tier-qualification activity aggregation.
 */
public enum OrderStatus {
    PLACED,
    DELIVERED,
    CANCELLED,
    RETURNED;

    /** Whether this order should count towards tier-qualification spend / order-count. */
    public boolean countsTowardsActivity() {
        return this == PLACED || this == DELIVERED;
    }
}
