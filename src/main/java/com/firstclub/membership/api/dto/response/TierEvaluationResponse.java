package com.firstclub.membership.api.dto.response;

import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.tier.UserActivitySnapshot;
import com.firstclub.membership.service.TierEvaluationResult;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public record TierEvaluationResponse(
        String userId,
        TierLevel eligibleTier,
        Activity activity,
        List<TierQualification> breakdown) {

    public static TierEvaluationResponse of(TierEvaluationResult result) {
        UserActivitySnapshot a = result.getActivity();
        Activity activity = new Activity(
                a.getOrderCount(),
                MoneyResponse.of(a.getTotalSpend()),
                a.getWindow().getStart(),
                a.getWindow().getEnd());
        List<TierQualification> breakdown = result.getBreakdown().stream()
                .map(q -> new TierQualification(q.getLevel(), q.isQualifies(), q.getCriteria()))
                .collect(Collectors.toList());
        return new TierEvaluationResponse(a.getUserId(), result.getEligibleTier(), activity, breakdown);
    }

    /** Activity aggregated over the rolling qualification window. */
    public record Activity(int orderCount, MoneyResponse totalSpend, Instant windowStart, Instant windowEnd) {
    }

    /** Per-tier qualification explanation. */
    public record TierQualification(TierLevel level, boolean qualifies, String criteria) {
    }
}
