package com.firstclub.membership.service;

import com.firstclub.membership.common.exception.EntityNotFoundException;
import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.model.MembershipPlan;
import com.firstclub.membership.domain.model.MembershipTier;
import com.firstclub.membership.repository.MembershipPlanRepository;
import com.firstclub.membership.repository.MembershipTierRepository;

import java.util.List;
import java.util.Objects;

/**
 * Read-side service exposing the membership catalogue: the available plans (billing cycles) and
 * tiers (with their configured perks and qualification criteria) a user chooses from.
 */
public final class MembershipCatalogService {

    private final MembershipPlanRepository planRepository;
    private final MembershipTierRepository tierRepository;

    public MembershipCatalogService(MembershipPlanRepository planRepository,
                                    MembershipTierRepository tierRepository) {
        this.planRepository = Objects.requireNonNull(planRepository);
        this.tierRepository = Objects.requireNonNull(tierRepository);
    }

    public List<MembershipPlan> listPlans() {
        return planRepository.findAll();
    }

    public List<MembershipTier> listTiers() {
        return tierRepository.findAllOrderedByRank();
    }

    public MembershipPlan getPlan(String planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new EntityNotFoundException("MembershipPlan", planId));
    }

    public MembershipPlan getPlanByCycle(BillingCycle billingCycle) {
        return planRepository.findByBillingCycle(billingCycle)
                .orElseThrow(() -> new EntityNotFoundException("MembershipPlan for cycle", billingCycle));
    }

    public MembershipTier getTier(TierLevel level) {
        return tierRepository.findByLevel(level)
                .orElseThrow(() -> new EntityNotFoundException("MembershipTier", level));
    }
}
