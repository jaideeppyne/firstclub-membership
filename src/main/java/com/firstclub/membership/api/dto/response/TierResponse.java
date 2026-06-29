package com.firstclub.membership.api.dto.response;

import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.model.MembershipTier;

import java.util.List;
import java.util.stream.Collectors;

public record TierResponse(
        TierLevel level,
        int rank,
        String displayName,
        MoneyResponse monthlyPrice,
        List<BenefitResponse> benefits,
        String qualificationCriteria) {

    public static TierResponse of(MembershipTier tier) {
        List<BenefitResponse> benefits = tier.getBenefits().stream()
                .map(BenefitResponse::of)
                .collect(Collectors.toList());
        return new TierResponse(
                tier.getLevel(),
                tier.getLevel().getRank(),
                tier.getDisplayName(),
                MoneyResponse.of(tier.getMonthlyPrice()),
                benefits,
                tier.getEligibility().describe());
    }
}
