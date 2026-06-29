package com.firstclub.membership.api.dto.response;

import com.firstclub.membership.domain.enums.TierChangeReason;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.subscription.TierChange;

import java.time.Instant;

public record TierChangeResponse(TierLevel from, TierLevel to, TierChangeReason reason, Instant at) {

    public static TierChangeResponse of(TierChange change) {
        return new TierChangeResponse(change.getFrom(), change.getTo(), change.getReason(), change.getAt());
    }
}
