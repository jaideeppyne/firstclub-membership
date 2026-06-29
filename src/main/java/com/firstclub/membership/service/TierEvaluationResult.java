package com.firstclub.membership.service;

import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.tier.UserActivitySnapshot;

import java.util.Collections;
import java.util.List;

/**
 * Outcome of evaluating a user's activity against every tier's criteria: the highest tier they
 * currently qualify for, the activity snapshot that was assessed, and a per-tier breakdown that
 * explains <em>why</em> (useful for transparency in API responses).
 */
public final class TierEvaluationResult {

    private final TierLevel eligibleTier;
    private final UserActivitySnapshot activity;
    private final List<TierQualification> breakdown;

    public TierEvaluationResult(TierLevel eligibleTier, UserActivitySnapshot activity,
                                List<TierQualification> breakdown) {
        this.eligibleTier = eligibleTier;
        this.activity = activity;
        this.breakdown = Collections.unmodifiableList(breakdown);
    }

    public TierLevel getEligibleTier() {
        return eligibleTier;
    }

    public UserActivitySnapshot getActivity() {
        return activity;
    }

    public List<TierQualification> getBreakdown() {
        return breakdown;
    }

    /** Per-tier explanation of whether the user meets its criteria. */
    public static final class TierQualification {
        private final TierLevel level;
        private final boolean qualifies;
        private final String criteria;

        public TierQualification(TierLevel level, boolean qualifies, String criteria) {
            this.level = level;
            this.qualifies = qualifies;
            this.criteria = criteria;
        }

        public TierLevel getLevel() {
            return level;
        }

        public boolean isQualifies() {
            return qualifies;
        }

        public String getCriteria() {
            return criteria;
        }
    }
}
