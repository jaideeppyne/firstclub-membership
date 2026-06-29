package com.firstclub.membership.domain.enums;

/**
 * The billing cadence a member commits to when subscribing.
 *
 * <p>A {@code BillingCycle} captures <em>how long</em> a membership lasts and how
 * many monthly "run-rate" units it bills for. Pricing strategies use {@link #getMonths()}
 * to convert a per-month tier price into the price for the whole commitment, and to
 * reward longer commitments with a discount.</p>
 */
public enum BillingCycle {

    MONTHLY("Monthly", 1),
    QUARTERLY("Quarterly", 3),
    YEARLY("Yearly", 12);

    private final String displayName;
    private final int months;

    BillingCycle(String displayName, int months) {
        this.displayName = displayName;
        this.months = months;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Number of calendar months covered by one billing of this cycle. */
    public int getMonths() {
        return months;
    }
}
