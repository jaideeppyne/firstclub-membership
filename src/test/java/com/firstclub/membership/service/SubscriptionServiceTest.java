package com.firstclub.membership.service;

import com.firstclub.membership.bootstrap.MembershipModule;
import com.firstclub.membership.common.MutableClock;
import com.firstclub.membership.common.exception.DuplicateSubscriptionException;
import com.firstclub.membership.common.exception.EntityNotFoundException;
import com.firstclub.membership.common.exception.TierTransitionException;
import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.Cohort;
import com.firstclub.membership.domain.enums.OrderStatus;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.model.User;
import com.firstclub.membership.domain.subscription.Subscription;
import com.firstclub.membership.domain.vo.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubscriptionServiceTest {

    private MutableClock clock;
    private MembershipModule module;
    private SubscriptionService service;

    @BeforeEach
    void setUp() {
        clock = MutableClock.at(Instant.parse("2026-01-01T00:00:00Z"));
        module = new MembershipModule(clock, MembershipModule.defaultCommitmentDiscounts(), 30);
        service = module.subscriptionService();
        module.userRepository().save(User.builder().id("u1").name("U1").email("u1@x.io").build());
        module.userRepository().save(User.builder().id("corp").name("Corp").email("c@x.io")
                .cohort(Cohort.CORPORATE).build());
    }

    @Test
    void subscribeCreatesActiveMembershipWithExpiry() {
        Subscription s = service.subscribe("u1", BillingCycle.MONTHLY, TierLevel.SILVER, true);
        assertEquals(SubscriptionStatus.ACTIVE, s.getStatus());
        assertEquals(TierLevel.SILVER, s.getTier());
        assertEquals(Instant.parse("2026-02-01T00:00:00Z"), s.getExpiresAt());
    }

    @Test
    void duplicateSubscribeIsRejected() {
        service.subscribe("u1", BillingCycle.MONTHLY, TierLevel.SILVER, true);
        assertThrows(DuplicateSubscriptionException.class,
                () -> service.subscribe("u1", BillingCycle.YEARLY, TierLevel.GOLD, true));
    }

    @Test
    void upgradeAndDowngradeEnforceDirection() {
        service.subscribe("u1", BillingCycle.MONTHLY, TierLevel.SILVER, true);
        assertEquals(TierLevel.GOLD, service.upgrade("u1", TierLevel.GOLD).getTier());
        assertEquals(TierLevel.SILVER, service.downgrade("u1", TierLevel.SILVER).getTier());
        assertThrows(TierTransitionException.class, () -> service.upgrade("u1", TierLevel.SILVER));
        assertThrows(TierTransitionException.class, () -> service.downgrade("u1", TierLevel.GOLD));
    }

    @Test
    void renewExtendsExpiry() {
        service.subscribe("u1", BillingCycle.MONTHLY, TierLevel.SILVER, true);
        Instant before = service.getCurrentMembership("u1").getExpiresAt();
        Subscription renewed = service.renew("u1");
        assertTrue(renewed.getExpiresAt().isAfter(before));
    }

    @Test
    void cancelEndsMembership() {
        service.subscribe("u1", BillingCycle.MONTHLY, TierLevel.SILVER, true);
        service.cancel("u1");
        assertThrows(EntityNotFoundException.class, () -> service.getCurrentMembership("u1"));
    }

    @Test
    void membershipExpiresAfterPaidPeriod() {
        service.subscribe("u1", BillingCycle.MONTHLY, TierLevel.SILVER, false);
        clock.advance(Duration.ofDays(40));
        assertThrows(EntityNotFoundException.class, () -> service.getCurrentMembership("u1"));
        assertTrue(module.analyticsListener().countOf("SubscriptionExpiredEvent") >= 1);
    }

    @Test
    void autoQualificationPromotesByActivity() {
        service.subscribe("u1", BillingCycle.MONTHLY, TierLevel.SILVER, true);
        for (int i = 0; i < 6; i++) {
            module.orderService().placeOrder("u1", Money.of(1000), OrderStatus.DELIVERED);
        }
        assertEquals(TierLevel.GOLD, service.syncTierToEligibility("u1").getTier());
    }

    @Test
    void cohortQualifiesWithoutOrders() {
        assertEquals(TierLevel.GOLD, module.tierEvaluationService().evaluate("corp").getEligibleTier());
    }
}
