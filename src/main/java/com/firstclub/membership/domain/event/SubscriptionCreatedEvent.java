package com.firstclub.membership.domain.event;

import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.TierLevel;

import java.time.Instant;

/** Published when a member subscribes for the first time. */
public final class SubscriptionCreatedEvent extends AbstractDomainEvent {

    private final TierLevel tier;
    private final BillingCycle billingCycle;

    public SubscriptionCreatedEvent(String userId, String subscriptionId, TierLevel tier,
                                    BillingCycle billingCycle, Instant occurredAt) {
        super(userId, subscriptionId, occurredAt);
        this.tier = tier;
        this.billingCycle = billingCycle;
    }

    public TierLevel getTier() {
        return tier;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    @Override
    public String summary() {
        return "Subscribed to " + tier + " (" + billingCycle + ")";
    }
}
