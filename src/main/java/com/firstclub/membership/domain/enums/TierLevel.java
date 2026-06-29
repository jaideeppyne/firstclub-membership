package com.firstclub.membership.domain.enums;

import java.util.Optional;

/**
 * Ordered membership tiers. The {@code rank} encodes progression: a higher rank is a
 * "better" tier that unlocks strictly more perks. Keeping the ordering on the enum
 * (rather than scattering comparisons across the codebase) gives every consumer a single,
 * authoritative notion of "upgrade" vs "downgrade".
 */
public enum TierLevel {

    SILVER(1, "Silver"),
    GOLD(2, "Gold"),
    PLATINUM(3, "Platinum");

    private final int rank;
    private final String displayName;

    TierLevel(int rank, String displayName) {
        this.rank = rank;
        this.displayName = displayName;
    }

    public int getRank() {
        return rank;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isHigherThan(TierLevel other) {
        return this.rank > other.rank;
    }

    public boolean isLowerThan(TierLevel other) {
        return this.rank < other.rank;
    }

    /** The next tier up, or empty when already at the top. */
    public Optional<TierLevel> next() {
        return fromRank(this.rank + 1);
    }

    /** The next tier down, or empty when already at the bottom. */
    public Optional<TierLevel> previous() {
        return fromRank(this.rank - 1);
    }

    public static Optional<TierLevel> fromRank(int rank) {
        for (TierLevel level : values()) {
            if (level.rank == rank) {
                return Optional.of(level);
            }
        }
        return Optional.empty();
    }

    /** The lowest (entry) tier — used as a safe default for new members. */
    public static TierLevel lowest() {
        return SILVER;
    }
}
