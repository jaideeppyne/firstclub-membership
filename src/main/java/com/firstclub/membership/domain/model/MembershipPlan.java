package com.firstclub.membership.domain.model;

import com.firstclub.membership.common.exception.ValidationException;
import com.firstclub.membership.domain.enums.BillingCycle;

import java.util.Objects;

/**
 * A purchasable membership <em>plan</em> — i.e. a billing-cycle option (Monthly / Quarterly /
 * Yearly) the user can subscribe to.
 *
 * <p>Deliberately, a plan does <strong>not</strong> hard-code a price: the payable amount is a
 * function of the chosen plan <em>and</em> tier, so it is computed on demand by the pricing
 * strategy. This avoids duplicating/duplicately-maintaining a price matrix on the entity.</p>
 */
public final class MembershipPlan {

    private final String id;
    private final BillingCycle billingCycle;
    private final String name;
    private final String description;

    public MembershipPlan(String id, BillingCycle billingCycle, String name, String description) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("Plan id is required");
        }
        this.id = id;
        this.billingCycle = Objects.requireNonNull(billingCycle, "billingCycle");
        this.name = Objects.requireNonNull(name, "name");
        this.description = description == null ? "" : description;
    }

    public String getId() {
        return id;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
