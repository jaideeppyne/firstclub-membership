package com.firstclub.membership.repository.inmemory;

import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.model.MembershipPlan;
import com.firstclub.membership.repository.MembershipPlanRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/** Thread-safe in-memory {@link MembershipPlanRepository}. */
public final class InMemoryMembershipPlanRepository implements MembershipPlanRepository {

    private final ConcurrentMap<String, MembershipPlan> store = new ConcurrentHashMap<>();

    @Override
    public MembershipPlan save(MembershipPlan plan) {
        store.put(plan.getId(), plan);
        return plan;
    }

    @Override
    public Optional<MembershipPlan> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<MembershipPlan> findByBillingCycle(BillingCycle billingCycle) {
        return store.values().stream()
                .filter(p -> p.getBillingCycle() == billingCycle)
                .findFirst();
    }

    @Override
    public List<MembershipPlan> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparingInt(p -> p.getBillingCycle().getMonths()))
                .collect(Collectors.toList());
    }
}
