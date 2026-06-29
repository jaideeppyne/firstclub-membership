package com.firstclub.membership.api.dto.response;

import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.model.MembershipPlan;

public record PlanResponse(String id, BillingCycle billingCycle, String name, String description, int months) {

    public static PlanResponse of(MembershipPlan plan) {
        return new PlanResponse(plan.getId(), plan.getBillingCycle(), plan.getName(),
                plan.getDescription(), plan.getBillingCycle().getMonths());
    }
}
