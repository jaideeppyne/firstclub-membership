package com.firstclub.membership.bootstrap;

import com.firstclub.membership.common.IdGenerator;
import com.firstclub.membership.common.SequentialIdGenerator;
import com.firstclub.membership.domain.benefit.BenefitEngine;
import com.firstclub.membership.domain.benefit.Benefits;
import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.Cohort;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.event.DomainEventPublisher;
import com.firstclub.membership.domain.event.SynchronousEventPublisher;
import com.firstclub.membership.domain.event.listener.AnalyticsListener;
import com.firstclub.membership.domain.event.listener.AuditTrailListener;
import com.firstclub.membership.domain.event.listener.LoggingNotificationListener;
import com.firstclub.membership.domain.model.MembershipPlan;
import com.firstclub.membership.domain.model.MembershipTier;
import com.firstclub.membership.domain.pricing.PricingStrategy;
import com.firstclub.membership.domain.pricing.StandardPricingStrategy;
import com.firstclub.membership.domain.tier.TierSpecifications;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.domain.vo.Percentage;
import com.firstclub.membership.repository.MembershipPlanRepository;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.repository.OrderRepository;
import com.firstclub.membership.repository.SubscriptionRepository;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.repository.inmemory.InMemoryMembershipPlanRepository;
import com.firstclub.membership.repository.inmemory.InMemoryMembershipTierRepository;
import com.firstclub.membership.repository.inmemory.InMemoryOrderRepository;
import com.firstclub.membership.repository.inmemory.InMemorySubscriptionRepository;
import com.firstclub.membership.repository.inmemory.InMemoryUserRepository;
import com.firstclub.membership.service.CheckoutService;
import com.firstclub.membership.service.MembershipCatalogService;
import com.firstclub.membership.service.OrderService;
import com.firstclub.membership.service.PricingService;
import com.firstclub.membership.service.SubscriptionService;
import com.firstclub.membership.service.TierEvaluationService;
import com.firstclub.membership.service.UserService;
import com.firstclub.membership.service.concurrency.LockRegistry;

import java.time.Clock;
import java.util.EnumMap;
import java.util.Map;

/**
 * Pure-Java <b>composition root</b> for the membership domain: it constructs the object graph
 * (repositories, strategies, event wiring, services) and seeds the plan/tier catalogue.
 *
 * <p>Crucially, it has no framework dependencies. The Spring configuration delegates to this
 * class to obtain ready-made beans, and the headless {@code SelfCheck} demo uses it directly —
 * so there is exactly one definition of how the system is wired, and the core can be exercised
 * with or without Spring.</p>
 */
public final class MembershipModule {

    // Repositories
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final MembershipPlanRepository planRepository;
    private final MembershipTierRepository tierRepository;
    private final SubscriptionRepository subscriptionRepository;

    // Infrastructure
    private final IdGenerator idGenerator;
    private final Clock clock;
    private final DomainEventPublisher eventPublisher;
    private final AuditTrailListener auditTrailListener;
    private final AnalyticsListener analyticsListener;
    private final LockRegistry lockRegistry;

    // Services
    private final UserService userService;
    private final PricingService pricingService;
    private final MembershipCatalogService catalogService;
    private final OrderService orderService;
    private final TierEvaluationService tierEvaluationService;
    private final SubscriptionService subscriptionService;
    private final CheckoutService checkoutService;

    public MembershipModule() {
        this(Clock.systemUTC(), defaultCommitmentDiscounts(), 30);
    }

    public MembershipModule(Clock clock, Map<BillingCycle, Percentage> commitmentDiscounts,
                            int activityWindowDays) {
        this.clock = clock;

        this.userRepository = new InMemoryUserRepository();
        this.orderRepository = new InMemoryOrderRepository();
        this.planRepository = new InMemoryMembershipPlanRepository();
        this.tierRepository = new InMemoryMembershipTierRepository();
        this.subscriptionRepository = new InMemorySubscriptionRepository();

        this.idGenerator = new SequentialIdGenerator();
        this.lockRegistry = new LockRegistry();

        // Observer wiring: register the standard listeners with the publisher.
        SynchronousEventPublisher publisher = new SynchronousEventPublisher();
        this.auditTrailListener = new AuditTrailListener();
        this.analyticsListener = new AnalyticsListener();
        publisher.register(auditTrailListener);
        publisher.register(analyticsListener);
        publisher.register(new LoggingNotificationListener());
        this.eventPublisher = publisher;

        PricingStrategy pricingStrategy = new StandardPricingStrategy(commitmentDiscounts);

        this.userService = new UserService(userRepository, idGenerator);
        this.catalogService = new MembershipCatalogService(planRepository, tierRepository);
        this.pricingService = new PricingService(tierRepository, pricingStrategy);
        this.orderService = new OrderService(orderRepository, userRepository, idGenerator, clock);
        this.tierEvaluationService = new TierEvaluationService(
                userRepository, orderRepository, tierRepository, clock, activityWindowDays);
        this.subscriptionService = new SubscriptionService(
                subscriptionRepository, userRepository, catalogService, pricingService,
                tierEvaluationService, eventPublisher, lockRegistry, idGenerator, clock);
        this.checkoutService = new CheckoutService(
                subscriptionRepository, tierRepository, new BenefitEngine(), clock);

        seedCatalog();
    }

    public static Map<BillingCycle, Percentage> defaultCommitmentDiscounts() {
        Map<BillingCycle, Percentage> discounts = new EnumMap<>(BillingCycle.class);
        discounts.put(BillingCycle.MONTHLY, Percentage.zero());
        discounts.put(BillingCycle.QUARTERLY, Percentage.of(5));
        discounts.put(BillingCycle.YEARLY, Percentage.of(15));
        return discounts;
    }

    /**
     * Seeds the default catalogue. This is the single place where tiers, their perks and their
     * qualification criteria are configured — adding/altering a tier is a localised change here.
     */
    private void seedCatalog() {
        // ----- Plans (billing cycles) -----
        planRepository.save(new MembershipPlan("PLAN_MONTHLY", BillingCycle.MONTHLY,
                "Monthly", "Billed every month — maximum flexibility"));
        planRepository.save(new MembershipPlan("PLAN_QUARTERLY", BillingCycle.QUARTERLY,
                "Quarterly", "Billed every 3 months — save 5%"));
        planRepository.save(new MembershipPlan("PLAN_YEARLY", BillingCycle.YEARLY,
                "Yearly", "Billed annually — best value, save 15%"));

        // ----- Tiers (perks + qualification criteria), configurable per tier -----
        tierRepository.save(MembershipTier.builder(TierLevel.SILVER)
                .monthlyPrice(Money.of(99))
                .benefit(Benefits.freeDeliveryAbove(Money.of(499)))
                .benefit(Benefits.percentageDiscount(5))
                .eligibility(TierSpecifications.anyMember())
                .build());

        tierRepository.save(MembershipTier.builder(TierLevel.GOLD)
                .monthlyPrice(Money.of(199))
                .benefit(Benefits.freeDelivery())
                .benefit(Benefits.percentageDiscount(10))
                .benefit(Benefits.exclusiveDeals("GOLD10", "GOLDFEST"))
                .eligibility(
                        TierSpecifications.minOrders(5)
                                .and(TierSpecifications.minSpend(Money.of(5000)))
                                .or(TierSpecifications.inCohort(Cohort.CORPORATE)))
                .build());

        tierRepository.save(MembershipTier.builder(TierLevel.PLATINUM)
                .monthlyPrice(Money.of(399))
                .benefit(Benefits.freeDelivery())
                .benefit(Benefits.percentageDiscount(15))
                .benefit(Benefits.exclusiveDeals("PLAT15", "VIPELITE"))
                .benefit(Benefits.earlyAccess(24))
                .benefit(Benefits.prioritySupport())
                .eligibility(
                        TierSpecifications.minOrders(10)
                                .and(TierSpecifications.minSpend(Money.of(20000)))
                                .or(TierSpecifications.inCohort(Cohort.VIP_PARTNER)))
                .build());
    }

    // ----- Accessors -----
    public UserRepository userRepository() {
        return userRepository;
    }

    public OrderRepository orderRepository() {
        return orderRepository;
    }

    public MembershipPlanRepository planRepository() {
        return planRepository;
    }

    public MembershipTierRepository tierRepository() {
        return tierRepository;
    }

    public SubscriptionRepository subscriptionRepository() {
        return subscriptionRepository;
    }

    public IdGenerator idGenerator() {
        return idGenerator;
    }

    public Clock clock() {
        return clock;
    }

    public DomainEventPublisher eventPublisher() {
        return eventPublisher;
    }

    public AuditTrailListener auditTrailListener() {
        return auditTrailListener;
    }

    public AnalyticsListener analyticsListener() {
        return analyticsListener;
    }

    public UserService userService() {
        return userService;
    }

    public PricingService pricingService() {
        return pricingService;
    }

    public MembershipCatalogService catalogService() {
        return catalogService;
    }

    public OrderService orderService() {
        return orderService;
    }

    public TierEvaluationService tierEvaluationService() {
        return tierEvaluationService;
    }

    public SubscriptionService subscriptionService() {
        return subscriptionService;
    }

    public CheckoutService checkoutService() {
        return checkoutService;
    }
}
