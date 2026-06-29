package com.firstclub.membership.demo;

import com.firstclub.membership.bootstrap.MembershipModule;
import com.firstclub.membership.common.MutableClock;
import com.firstclub.membership.common.exception.DuplicateSubscriptionException;
import com.firstclub.membership.common.exception.OptimisticLockException;
import com.firstclub.membership.common.exception.TierTransitionException;
import com.firstclub.membership.domain.benefit.CheckoutQuote;
import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.Cohort;
import com.firstclub.membership.domain.enums.OrderStatus;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.model.Cart;
import com.firstclub.membership.domain.model.CartLine;
import com.firstclub.membership.domain.model.User;
import com.firstclub.membership.domain.pricing.PriceQuote;
import com.firstclub.membership.domain.subscription.Subscription;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.service.SubscriptionService;
import com.firstclub.membership.service.TierEvaluationResult;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A dependency-free, headless end-to-end demonstration and self-check of the entire membership
 * domain. It wires the system via {@link MembershipModule} (no Spring), drives every flow, and
 * asserts the expected outcomes — so the business logic can be verified with nothing more than a
 * JDK and {@code java}. The Spring REST API exposes exactly these same services over HTTP.
 */
public final class SelfCheck {

    private static int checks = 0;

    public static void main(String[] args) {
        MutableClock clock = MutableClock.at(Instant.parse("2026-01-01T00:00:00Z"));
        MembershipModule module = new MembershipModule(
                clock, MembershipModule.defaultCommitmentDiscounts(), 30);

        SubscriptionService subscriptions = module.subscriptionService();

        seedUsers(module);

        section("Catalogue");
        require(module.catalogService().listPlans().size() == 3, "expected 3 plans");
        require(module.catalogService().listTiers().size() == 3, "expected 3 tiers");
        System.out.println("  plans=" + module.catalogService().listPlans().size()
                + " tiers=" + module.catalogService().listTiers().size());

        section("Pricing (commitment discount on longer cycles)");
        PriceQuote goldMonthly = module.pricingService().quote(TierLevel.GOLD, BillingCycle.MONTHLY);
        PriceQuote goldYearly = module.pricingService().quote(TierLevel.GOLD, BillingCycle.YEARLY);
        System.out.println("  GOLD monthly list=" + goldMonthly.getListPrice()
                + " payable=" + goldMonthly.getPayable());
        System.out.println("  GOLD yearly  list=" + goldYearly.getListPrice()
                + " payable=" + goldYearly.getPayable() + " (saved " + goldYearly.getCommitmentDiscount() + ")");
        require(goldMonthly.getPayable().equals(Money.of(199)), "gold monthly should be 199");
        require(goldYearly.getCommitmentDiscount().isPositive(), "yearly should carry a discount");
        require(goldYearly.getPayable().equals(Money.of(2029.80)), "gold yearly payable should be 2029.80");

        section("Subscribe (plan + tier)");
        Subscription u1 = subscriptions.subscribe("U1", BillingCycle.MONTHLY, TierLevel.SILVER, true);
        require(u1.isActive(), "U1 subscription should be active");
        require(u1.getTier() == TierLevel.SILVER, "U1 should start on SILVER");
        System.out.println("  U1 -> " + u1.getTier() + " " + u1.getStatus()
                + " expires " + u1.getExpiresAt());

        section("Duplicate subscribe is rejected");
        require(throwsException(() -> subscriptions.subscribe("U1", BillingCycle.MONTHLY, TierLevel.GOLD, true),
                DuplicateSubscriptionException.class), "duplicate subscribe must throw");
        System.out.println("  duplicate correctly rejected");

        section("Upgrade / downgrade with guard rails");
        Subscription upgraded = subscriptions.upgrade("U1", TierLevel.GOLD);
        require(upgraded.getTier() == TierLevel.GOLD, "U1 should be GOLD after upgrade");
        Subscription downgraded = subscriptions.downgrade("U1", TierLevel.SILVER);
        require(downgraded.getTier() == TierLevel.SILVER, "U1 should be SILVER after downgrade");
        require(throwsException(() -> subscriptions.upgrade("U1", TierLevel.SILVER), TierTransitionException.class),
                "upgrade to same/lower tier must throw");
        System.out.println("  upgrade->GOLD, downgrade->SILVER, illegal upgrade rejected");

        section("Checkout integration (member perks applied)");
        Cart cart = new Cart(Arrays.asList(
                new CartLine("TV-55", "electronics", Money.of(600), 1)), Money.of(50));
        CheckoutQuote quote = module.checkoutService().priceCheckout("U1", cart);
        System.out.println("  subtotal=" + quote.getOriginalSubtotal()
                + " discount=" + quote.getTotalDiscount()
                + " delivery=" + quote.getDeliveryFee()
                + " payable=" + quote.getPayableTotal()
                + " perks=" + quote.getUnlockedPerks());
        require(quote.isFreeDelivery(), "Silver free delivery should apply over 499");
        require(quote.getTotalDiscount().equals(Money.of(30)), "Silver 5% of 600 should be 30");
        require(quote.getPayableTotal().equals(Money.of(570)), "payable should be 570");

        section("Automatic tier qualification (order activity)");
        for (int i = 0; i < 6; i++) {
            module.orderService().placeOrder("U1", Money.of(1000), OrderStatus.DELIVERED);
        }
        TierEvaluationResult eval = module.tierEvaluationService().evaluate("U1");
        System.out.println("  U1 activity: orders=" + eval.getActivity().getOrderCount()
                + " spend=" + eval.getActivity().getTotalSpend()
                + " => eligible " + eval.getEligibleTier());
        require(eval.getEligibleTier() == TierLevel.GOLD, "6 orders / 6000 spend should qualify for GOLD");
        Subscription synced = subscriptions.syncTierToEligibility("U1");
        require(synced.getTier() == TierLevel.GOLD, "auto-qualification should promote U1 to GOLD");
        boolean hasAuto = synced.getTierHistory().stream()
                .anyMatch(tc -> tc.getReason().name().equals("AUTO_QUALIFICATION"));
        require(hasAuto, "history should record AUTO_QUALIFICATION");
        System.out.println("  U1 auto-promoted to " + synced.getTier());

        section("Cohort-based qualification");
        TierEvaluationResult corp = module.tierEvaluationService().evaluate("U2");
        require(corp.getEligibleTier() == TierLevel.GOLD, "CORPORATE cohort should qualify for GOLD");
        TierEvaluationResult vip = module.tierEvaluationService().evaluate("U3");
        require(vip.getEligibleTier() == TierLevel.PLATINUM, "VIP_PARTNER cohort should qualify for PLATINUM");
        System.out.println("  U2(CORPORATE)=" + corp.getEligibleTier()
                + ", U3(VIP_PARTNER)=" + vip.getEligibleTier());

        section("Renew extends expiry");
        Instant beforeExpiry = subscriptions.getCurrentMembership("U1").getExpiresAt();
        Subscription renewed = subscriptions.renew("U1");
        require(renewed.getExpiresAt().isAfter(beforeExpiry), "renew should push expiry out");
        System.out.println("  expiry " + beforeExpiry + " -> " + renewed.getExpiresAt());

        section("Expiry transition after the paid period");
        subscriptions.subscribe("U3", BillingCycle.MONTHLY, TierLevel.PLATINUM, false);
        clock.advance(Duration.ofDays(40));
        require(throwsException(() -> subscriptions.getCurrentMembership("U3"),
                com.firstclub.membership.common.exception.EntityNotFoundException.class),
                "expired membership should no longer be 'current'");
        require(module.analyticsListener().countOf("SubscriptionExpiredEvent") >= 1,
                "an expiry event should have been published");
        Subscription reactivated = subscriptions.renew("U3");
        require(reactivated.getStatus() == SubscriptionStatus.ACTIVE, "renew should reactivate U3");
        System.out.println("  U3 expired then reactivated -> " + reactivated.getStatus());

        section("Cancellation is terminal");
        subscriptions.cancel("U1");
        require(throwsException(() -> subscriptions.getCurrentMembership("U1"),
                com.firstclub.membership.common.exception.EntityNotFoundException.class),
                "cancelled member has no active membership");
        System.out.println("  U1 cancelled");

        section("Concurrency: only one subscribe wins for the same user");
        module.userRepository().save(User.builder().id("U4").name("Race").email("r@x.io").build());
        int threads = 16;
        AtomicInteger success = new AtomicInteger();
        AtomicInteger duplicates = new AtomicInteger();
        runConcurrently(threads, () -> {
            try {
                subscriptions.subscribe("U4", BillingCycle.YEARLY, TierLevel.SILVER, true);
                success.incrementAndGet();
            } catch (DuplicateSubscriptionException e) {
                duplicates.incrementAndGet();
            }
        });
        System.out.println("  threads=" + threads + " success=" + success.get()
                + " duplicates=" + duplicates.get());
        require(success.get() == 1, "exactly one concurrent subscribe should succeed");
        require(duplicates.get() == threads - 1, "all other concurrent subscribes should be rejected");

        section("Concurrency: optimistic lock blocks lost updates");
        Subscription base = module.subscriptionRepository().findActiveByUserId("U4").get();
        Subscription copyA = module.subscriptionRepository().findById(base.getId()).get();
        Subscription copyB = module.subscriptionRepository().findById(base.getId()).get();
        copyA.cancel(clock.instant());
        module.subscriptionRepository().save(copyA);                 // succeeds, bumps version
        copyB.setAutoRenew(false, clock.instant());
        require(throwsException(() -> module.subscriptionRepository().save(copyB), OptimisticLockException.class),
                "stale write must be rejected by optimistic locking");
        System.out.println("  stale concurrent write correctly rejected");

        section("Audit trail + analytics (Observer)");
        System.out.println("  U1 audit trail:");
        module.auditTrailListener().eventsFor("U1")
                .forEach(e -> System.out.println("    - " + e.occurredAt() + " " + e.type() + ": " + e.summary()));
        System.out.println("  analytics: " + module.analyticsListener().snapshot());

        System.out.println();
        System.out.println("=========================================================");
        System.out.println(" ALL " + checks + " CHECKS PASSED");
        System.out.println("=========================================================");
    }

    private static void seedUsers(MembershipModule module) {
        module.userRepository().save(User.builder().id("U1").name("Alice").email("alice@x.io").build());
        module.userRepository().save(User.builder().id("U2").name("Bob (Corporate)")
                .email("bob@corp.io").cohort(Cohort.CORPORATE).build());
        module.userRepository().save(User.builder().id("U3").name("Carol (VIP)")
                .email("carol@vip.io").cohort(Cohort.VIP_PARTNER).build());
    }

    // ---- tiny test harness ----

    private static void section(String title) {
        System.out.println();
        System.out.println("== " + title + " ==");
    }

    private static void require(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError("CHECK FAILED: " + message);
        }
    }

    private static boolean throwsException(Runnable action, Class<? extends Throwable> expected) {
        try {
            action.run();
            return false;
        } catch (Throwable t) {
            return expected.isInstance(t);
        }
    }

    private static void runConcurrently(int threads, Runnable action) {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    start.await();
                    action.run();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        try {
            done.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        pool.shutdownNow();
    }
}
