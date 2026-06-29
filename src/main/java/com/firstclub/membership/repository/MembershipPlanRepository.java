package com.firstclub.membership.repository;

import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.model.MembershipPlan;

import java.util.List;
import java.util.Optional;

/** Persistence port for the catalogue of {@link MembershipPlan}s (billing-cycle options). */
public interface MembershipPlanRepository {

    MembershipPlan save(MembershipPlan plan);

    Optional<MembershipPlan> findById(String id);

    Optional<MembershipPlan> findByBillingCycle(BillingCycle billingCycle);

    List<MembershipPlan> findAll();
}
