package com.firstclub.membership.domain.subscription;

import com.firstclub.membership.common.exception.InvalidSubscriptionStateException;
import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierChangeReason;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.vo.DateRange;
import com.firstclub.membership.domain.vo.Money;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SubscriptionStateTest {

    private final Instant t0 = Instant.parse("2026-01-01T00:00:00Z");

    private Subscription pending() {
        return Subscription.builder()
                .id("SUB-1").userId("u").planId("PLAN_MONTHLY")
                .billingCycle(BillingCycle.MONTHLY).tier(TierLevel.SILVER)
                .pricePaid(Money.of(99))
                .period(DateRange.of(t0, t0.plusSeconds(86400)))
                .createdAt(t0)
                .build();
    }

    @Test
    void activatesFromPending() {
        Subscription s = pending();
        s.activate(t0);
        assertEquals(SubscriptionStatus.ACTIVE, s.getStatus());
    }

    @Test
    void cancellationIsTerminal() {
        Subscription s = pending();
        s.activate(t0);
        s.cancel(t0);
        assertEquals(SubscriptionStatus.CANCELLED, s.getStatus());
        assertThrows(InvalidSubscriptionStateException.class, () -> s.cancel(t0));
        assertThrows(InvalidSubscriptionStateException.class,
                () -> s.changeTier(TierLevel.GOLD, TierChangeReason.UPGRADE, t0));
    }

    @Test
    void expiredCanBeRenewedButNotTierChanged() {
        Subscription s = pending();
        s.activate(t0);
        s.expire(t0);
        assertEquals(SubscriptionStatus.EXPIRED, s.getStatus());
        assertThrows(InvalidSubscriptionStateException.class,
                () -> s.changeTier(TierLevel.GOLD, TierChangeReason.UPGRADE, t0));

        Instant later = t0.plusSeconds(100);
        s.renew(DateRange.of(later, later.plusSeconds(86400)), Money.of(99), later);
        assertEquals(SubscriptionStatus.ACTIVE, s.getStatus());
    }

    @Test
    void tierChangeIsRecordedInHistory() {
        Subscription s = pending();
        s.activate(t0);
        s.changeTier(TierLevel.GOLD, TierChangeReason.UPGRADE, t0);
        assertEquals(TierLevel.GOLD, s.getTier());
        // INITIAL + UPGRADE
        assertEquals(2, s.getTierHistory().size());
    }
}
