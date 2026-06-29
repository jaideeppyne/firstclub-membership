package com.firstclub.membership.api.dto.response;

import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.subscription.Subscription;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public record SubscriptionResponse(
        String id,
        String userId,
        String planId,
        BillingCycle billingCycle,
        TierLevel tier,
        SubscriptionStatus status,
        MoneyResponse pricePaid,
        Instant startsAt,
        Instant expiresAt,
        boolean autoRenew,
        long version,
        List<TierChangeResponse> tierHistory) {

    public static SubscriptionResponse of(Subscription s) {
        List<TierChangeResponse> history = s.getTierHistory().stream()
                .map(TierChangeResponse::of)
                .collect(Collectors.toList());
        return new SubscriptionResponse(
                s.getId(),
                s.getUserId(),
                s.getPlanId(),
                s.getBillingCycle(),
                s.getTier(),
                s.getStatus(),
                MoneyResponse.of(s.getPricePaid()),
                s.getPeriod().getStart(),
                s.getExpiresAt(),
                s.isAutoRenew(),
                s.getVersion(),
                history);
    }
}
