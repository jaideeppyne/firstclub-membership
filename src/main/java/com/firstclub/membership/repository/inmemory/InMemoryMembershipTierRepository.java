package com.firstclub.membership.repository.inmemory;

import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.model.MembershipTier;
import com.firstclub.membership.repository.MembershipTierRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/** Thread-safe in-memory {@link MembershipTierRepository}, keyed by {@link TierLevel}. */
public final class InMemoryMembershipTierRepository implements MembershipTierRepository {

    private final ConcurrentMap<TierLevel, MembershipTier> store = new ConcurrentHashMap<>();

    @Override
    public MembershipTier save(MembershipTier tier) {
        store.put(tier.getLevel(), tier);
        return tier;
    }

    @Override
    public Optional<MembershipTier> findByLevel(TierLevel level) {
        return Optional.ofNullable(store.get(level));
    }

    @Override
    public List<MembershipTier> findAllOrderedByRank() {
        return store.values().stream()
                .sorted(Comparator.comparingInt(t -> t.getLevel().getRank()))
                .collect(Collectors.toList());
    }
}
