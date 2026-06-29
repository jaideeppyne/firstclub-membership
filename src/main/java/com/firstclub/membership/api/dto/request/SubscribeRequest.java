package com.firstclub.membership.api.dto.request;

import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.TierLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Request body to subscribe a user to a plan (billing cycle) at a tier. */
public record SubscribeRequest(
        @NotBlank String userId,
        @NotNull BillingCycle billingCycle,
        @NotNull TierLevel tier,
        Boolean autoRenew) {

    public boolean autoRenewOrDefault() {
        return autoRenew == null || autoRenew;
    }
}
