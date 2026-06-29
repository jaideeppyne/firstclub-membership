package com.firstclub.membership.api.dto.response;

import com.firstclub.membership.domain.benefit.Benefit;
import com.firstclub.membership.domain.enums.BenefitType;

public record BenefitResponse(BenefitType type, String description) {

    public static BenefitResponse of(Benefit benefit) {
        return new BenefitResponse(benefit.type(), benefit.describe());
    }
}
