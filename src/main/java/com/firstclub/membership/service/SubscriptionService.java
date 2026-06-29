package com.firstclub.membership.service;

import com.firstclub.membership.common.IdGenerator;
import com.firstclub.membership.common.exception.DuplicateSubscriptionException;
import com.firstclub.membership.common.exception.EntityNotFoundException;
import com.firstclub.membership.common.exception.TierTransitionException;
import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierChangeReason;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.event.DomainEventPublisher;
import com.firstclub.membership.domain.event.SubscriptionCancelledEvent;
import com.firstclub.membership.domain.event.SubscriptionCreatedEvent;
import com.firstclub.membership.domain.event.SubscriptionExpiredEvent;
import com.firstclub.membership.domain.event.SubscriptionRenewedEvent;
import com.firstclub.membership.domain.event.TierChangedEvent;
import com.firstclub.membership.domain.model.MembershipPlan;
import com.firstclub.membership.domain.model.MembershipTier;
import com.firstclub.membership.domain.pricing.PriceQuote;
import com.firstclub.membership.domain.subscription.Subscription;
import com.firstclub.membership.domain.vo.DateRange;
import com.firstclub.membership.repository.SubscriptionRepository;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.service.concurrency.LockRegistry;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Orchestrates the full subscription lifecycle: subscribe, upgrade, downgrade, cancel, renew and
 * automatic tier qualification. This is the transactional heart of the system.
 *
 * <h3>Concurrency</h3>
 * Every state-changing operation runs inside a per-user stripe lock ({@link LockRegistry}), which
 * serialises concurrent requests for the same member (so, e.g., two simultaneous "subscribe"
 * calls cannot both create an active membership). The {@link SubscriptionRepository} additionally
 * enforces optimistic locking as a second line of defence against lost updates. Distinct users
 * proceed fully in parallel.
 *
 * <h3>Decoupling</h3>
 * Side effects (audit, notifications, analytics) are emitted as domain events through the
 * {@link DomainEventPublisher}, so this service has no compile-time dependency on any of them.
 */
public final class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final MembershipCatalogService catalog;
    private final PricingService pricingService;
    private final TierEvaluationService tierEvaluationService;
    private final DomainEventPublisher events;
    private final LockRegistry lockRegistry;
    private final IdGenerator idGenerator;
    private final Clock clock;

    public SubscriptionService(SubscriptionRepository subscriptionRepository,
                               UserRepository userRepository,
                               MembershipCatalogService catalog,
                               PricingService pricingService,
                               TierEvaluationService tierEvaluationService,
                               DomainEventPublisher events,
                               LockRegistry lockRegistry,
                               IdGenerator idGenerator,
                               Clock clock) {
        this.subscriptionRepository = Objects.requireNonNull(subscriptionRepository);
        this.userRepository = Objects.requireNonNull(userRepository);
        this.catalog = Objects.requireNonNull(catalog);
        this.pricingService = Objects.requireNonNull(pricingService);
        this.tierEvaluationService = Objects.requireNonNull(tierEvaluationService);
        this.events = Objects.requireNonNull(events);
        this.lockRegistry = Objects.requireNonNull(lockRegistry);
        this.idGenerator = Objects.requireNonNull(idGenerator);
        this.clock = Objects.requireNonNull(clock);
    }

    // ----------------------------------------------------------------------
    // Commands
    // ----------------------------------------------------------------------

    /** Subscribe a user to a plan (billing cycle) at a chosen tier. */
    public Subscription subscribe(String userId, BillingCycle billingCycle, TierLevel tier, boolean autoRenew) {
        return lockRegistry.executeExclusively(userId, () -> {
            requireUser(userId);
            if (subscriptionRepository.findActiveByUserId(userId).isPresent()) {
                throw new DuplicateSubscriptionException(userId);
            }
            MembershipPlan plan = catalog.getPlanByCycle(billingCycle);
            MembershipTier tierConfig = catalog.getTier(tier);
            PriceQuote price = pricingService.quote(tierConfig, billingCycle);

            Instant now = clock.instant();
            DateRange period = DateRange.of(now, plusMonths(now, billingCycle.getMonths()));

            Subscription subscription = Subscription.builder()
                    .id(idGenerator.nextId("SUB"))
                    .userId(userId)
                    .planId(plan.getId())
                    .billingCycle(billingCycle)
                    .tier(tier)
                    .pricePaid(price.getPayable())
                    .period(period)
                    .autoRenew(autoRenew)
                    .createdAt(now)
                    .build();
            subscription.activate(now);

            Subscription saved = subscriptionRepository.save(subscription);
            events.publish(new SubscriptionCreatedEvent(userId, saved.getId(), tier, billingCycle, now));
            return saved;
        });
    }

    /** Move the member to a strictly higher tier. */
    public Subscription upgrade(String userId, TierLevel targetTier) {
        return changeTier(userId, targetTier, true);
    }

    /** Move the member to a strictly lower tier. */
    public Subscription downgrade(String userId, TierLevel targetTier) {
        return changeTier(userId, targetTier, false);
    }

    private Subscription changeTier(String userId, TierLevel targetTier, boolean upgrade) {
        return lockRegistry.executeExclusively(userId, () -> {
            Subscription subscription = currentActiveOrThrow(userId);
            TierLevel current = subscription.getTier();

            if (upgrade && !targetTier.isHigherThan(current)) {
                throw new TierTransitionException(
                        "Upgrade target " + targetTier + " must be higher than current tier " + current);
            }
            if (!upgrade && !targetTier.isLowerThan(current)) {
                throw new TierTransitionException(
                        "Downgrade target " + targetTier + " must be lower than current tier " + current);
            }
            catalog.getTier(targetTier); // ensure the target tier is configured

            Instant now = clock.instant();
            TierChangeReason reason = upgrade ? TierChangeReason.UPGRADE : TierChangeReason.DOWNGRADE;
            subscription.changeTier(targetTier, reason, now);

            Subscription saved = subscriptionRepository.save(subscription);
            events.publish(new TierChangedEvent(userId, saved.getId(), current, targetTier, reason, now));
            return saved;
        });
    }

    /** Cancel the member's active subscription (terminal). */
    public Subscription cancel(String userId) {
        return lockRegistry.executeExclusively(userId, () -> {
            Subscription subscription = currentActiveOrThrow(userId);
            Instant now = clock.instant();
            subscription.cancel(now);
            Subscription saved = subscriptionRepository.save(subscription);
            events.publish(new SubscriptionCancelledEvent(userId, saved.getId(), now));
            return saved;
        });
    }

    /** Renew/extend the membership: extends an active one, or reactivates an expired one. */
    public Subscription renew(String userId) {
        return lockRegistry.executeExclusively(userId, () -> {
            requireUser(userId);
            Instant now = clock.instant();

            Optional<Subscription> active = currentActive(userId);
            Subscription subscription;
            Instant extendFrom;
            if (active.isPresent()) {
                subscription = active.get();
                extendFrom = subscription.getExpiresAt();
            } else {
                subscription = mostRecent(userId)
                        .filter(s -> s.getStatus() == SubscriptionStatus.EXPIRED)
                        .orElseThrow(() -> new EntityNotFoundException("Renewable membership for user", userId));
                extendFrom = now;
            }

            MembershipTier tierConfig = catalog.getTier(subscription.getTier());
            PriceQuote price = pricingService.quote(tierConfig, subscription.getBillingCycle());
            Instant newExpiry = plusMonths(extendFrom, subscription.getBillingCycle().getMonths());
            DateRange newPeriod = DateRange.of(now, newExpiry);

            subscription.renew(newPeriod, price.getPayable(), now);
            Subscription saved = subscriptionRepository.save(subscription);
            events.publish(new SubscriptionRenewedEvent(userId, saved.getId(), newExpiry, now));
            return saved;
        });
    }

    /**
     * Reconcile the member's tier with the tier their activity now qualifies them for, promoting
     * them automatically if they have earned a higher tier. (Auto-qualification never demotes.)
     */
    public Subscription syncTierToEligibility(String userId) {
        return lockRegistry.executeExclusively(userId, () -> {
            Subscription subscription = currentActiveOrThrow(userId);
            TierLevel eligible = tierEvaluationService.evaluate(userId).getEligibleTier();
            if (eligible.isHigherThan(subscription.getTier())) {
                Instant now = clock.instant();
                TierLevel from = subscription.getTier();
                subscription.changeTier(eligible, TierChangeReason.AUTO_QUALIFICATION, now);
                Subscription saved = subscriptionRepository.save(subscription);
                events.publish(new TierChangedEvent(userId, saved.getId(), from, eligible,
                        TierChangeReason.AUTO_QUALIFICATION, now));
                return saved;
            }
            return subscription;
        });
    }

    // ----------------------------------------------------------------------
    // Queries
    // ----------------------------------------------------------------------

    /** The member's current (active) membership, including its tier and expiry. */
    public Subscription getCurrentMembership(String userId) {
        requireUser(userId);
        return lockRegistry.executeExclusively(userId,
                () -> currentActive(userId)
                        .orElseThrow(() -> new EntityNotFoundException("Active membership for user", userId)));
    }

    /** Full subscription history for a member (active, expired, cancelled). */
    public List<Subscription> listMemberships(String userId) {
        requireUser(userId);
        return subscriptionRepository.findByUserId(userId);
    }

    // ----------------------------------------------------------------------
    // Internal helpers (always invoked while holding the user's stripe lock)
    // ----------------------------------------------------------------------

    private Subscription currentActiveOrThrow(String userId) {
        requireUser(userId);
        return currentActive(userId)
                .orElseThrow(() -> new EntityNotFoundException("Active membership for user", userId));
    }

    /**
     * Returns the active membership, transparently transitioning it to EXPIRED (and emitting the
     * event) first if its paid period has elapsed — so callers always see an accurate status.
     */
    private Optional<Subscription> currentActive(String userId) {
        Optional<Subscription> opt = subscriptionRepository.findActiveByUserId(userId);
        if (!opt.isPresent()) {
            return Optional.empty();
        }
        Subscription subscription = opt.get();
        Instant now = clock.instant();
        if (subscription.expireIfDue(now)) {
            Subscription saved = subscriptionRepository.save(subscription);
            events.publish(new SubscriptionExpiredEvent(userId, saved.getId(), now));
            return Optional.empty();
        }
        return Optional.of(subscription);
    }

    private Optional<Subscription> mostRecent(String userId) {
        List<Subscription> all = subscriptionRepository.findByUserId(userId);
        return all.isEmpty() ? Optional.empty() : Optional.of(all.get(all.size() - 1));
    }

    private void requireUser(String userId) {
        if (!userRepository.findById(userId).isPresent()) {
            throw new EntityNotFoundException("User", userId);
        }
    }

    private static Instant plusMonths(Instant from, int months) {
        return from.atZone(ZoneOffset.UTC).plusMonths(months).toInstant();
    }
}
