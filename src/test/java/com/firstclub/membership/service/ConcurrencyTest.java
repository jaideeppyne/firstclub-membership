package com.firstclub.membership.service;

import com.firstclub.membership.bootstrap.MembershipModule;
import com.firstclub.membership.common.MutableClock;
import com.firstclub.membership.common.exception.DuplicateSubscriptionException;
import com.firstclub.membership.common.exception.OptimisticLockException;
import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.model.User;
import com.firstclub.membership.domain.subscription.Subscription;
import com.firstclub.membership.repository.SubscriptionRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConcurrencyTest {

    private MembershipModule newModule() {
        MembershipModule module = new MembershipModule(
                MutableClock.at(Instant.parse("2026-01-01T00:00:00Z")),
                MembershipModule.defaultCommitmentDiscounts(), 30);
        module.userRepository().save(User.builder().id("race").name("Race").email("r@x.io").build());
        return module;
    }

    @Test
    void onlyOneConcurrentSubscribeWinsForTheSameUser() throws InterruptedException {
        MembershipModule module = newModule();
        SubscriptionService service = module.subscriptionService();

        int threads = 32;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger duplicates = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    start.await();
                    service.subscribe("race", BillingCycle.YEARLY, TierLevel.SILVER, true);
                    success.incrementAndGet();
                } catch (DuplicateSubscriptionException e) {
                    duplicates.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        assertTrue(done.await(10, TimeUnit.SECONDS));
        pool.shutdownNow();

        assertEquals(1, success.get(), "exactly one subscribe should succeed");
        assertEquals(threads - 1, duplicates.get(), "all others should be rejected as duplicates");
        assertEquals(1, module.subscriptionRepository().findByUserId("race").size());
    }

    @Test
    void optimisticLockRejectsStaleWrite() {
        MembershipModule module = newModule();
        module.subscriptionService().subscribe("race", BillingCycle.MONTHLY, TierLevel.SILVER, true);
        SubscriptionRepository repo = module.subscriptionRepository();

        Subscription base = repo.findActiveByUserId("race").get();
        Subscription copyA = repo.findById(base.getId()).get();
        Subscription copyB = repo.findById(base.getId()).get(); // same starting version

        copyA.cancel(Instant.parse("2026-01-02T00:00:00Z"));
        repo.save(copyA); // succeeds and bumps the stored version

        copyB.setAutoRenew(false, Instant.parse("2026-01-02T00:00:00Z"));
        assertThrows(OptimisticLockException.class, () -> repo.save(copyB));
    }
}
