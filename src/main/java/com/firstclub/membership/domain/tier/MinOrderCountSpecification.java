package com.firstclub.membership.domain.tier;

/** Satisfied when the user placed at least {@code minOrders} orders within the activity window. */
public final class MinOrderCountSpecification implements TierEligibilitySpecification {

    private final int minOrders;

    public MinOrderCountSpecification(int minOrders) {
        this.minOrders = minOrders;
    }

    @Override
    public boolean isSatisfiedBy(UserActivitySnapshot activity) {
        return activity.getOrderCount() >= minOrders;
    }

    @Override
    public String describe() {
        return "at least " + minOrders + " orders";
    }
}
