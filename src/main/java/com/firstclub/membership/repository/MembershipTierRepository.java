package com.firstclub.membership.repository;

import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.model.MembershipTier;

import java.util.List;
import java.util.Optional;

/** Persistence port for configured {@link MembershipTier}s. */
public interface MembershipTierRepository {

    MembershipTier save(MembershipTier tier);

    Optional<MembershipTier> findByLevel(TierLevel level);

    /** All tiers, ordered from lowest to highest rank. */
    List<MembershipTier> findAllOrderedByRank();
}
