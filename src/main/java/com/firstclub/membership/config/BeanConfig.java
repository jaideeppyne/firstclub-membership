package com.firstclub.membership.config;

import com.firstclub.membership.bootstrap.MembershipModule;
import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.event.listener.AnalyticsListener;
import com.firstclub.membership.domain.event.listener.AuditTrailListener;
import com.firstclub.membership.domain.vo.Percentage;
import com.firstclub.membership.repository.OrderRepository;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.service.CheckoutService;
import com.firstclub.membership.service.MembershipCatalogService;
import com.firstclub.membership.service.OrderService;
import com.firstclub.membership.service.PricingService;
import com.firstclub.membership.service.SubscriptionService;
import com.firstclub.membership.service.TierEvaluationService;
import com.firstclub.membership.service.UserService;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.EnumMap;
import java.util.Map;

/**
 * Spring wiring. Rather than annotate the domain/service classes with Spring stereotypes (which
 * would couple the core to the framework), this configuration builds a single framework-agnostic
 * {@link MembershipModule} and exposes its components as beans. The result: a clean hexagonal
 * boundary — Spring lives only at the edges (config + controllers), and the same core can run
 * with or without it (see {@code SelfCheck}).
 */
@Configuration
@EnableConfigurationProperties(MembershipProperties.class)
public class BeanConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public MembershipModule membershipModule(Clock clock, MembershipProperties properties) {
        Map<BillingCycle, Percentage> discounts = new EnumMap<>(BillingCycle.class);
        for (BillingCycle cycle : BillingCycle.values()) {
            discounts.put(cycle, Percentage.zero());
        }
        properties.getPricing().getCommitmentDiscounts()
                .forEach((cycle, percent) -> discounts.put(cycle, Percentage.of(percent)));

        return new MembershipModule(clock, discounts, properties.getTierEvaluation().getActivityWindowDays());
    }

    @Bean
    public UserService userService(MembershipModule module) {
        return module.userService();
    }

    @Bean
    public MembershipCatalogService catalogService(MembershipModule module) {
        return module.catalogService();
    }

    @Bean
    public PricingService pricingService(MembershipModule module) {
        return module.pricingService();
    }

    @Bean
    public OrderService orderService(MembershipModule module) {
        return module.orderService();
    }

    @Bean
    public TierEvaluationService tierEvaluationService(MembershipModule module) {
        return module.tierEvaluationService();
    }

    @Bean
    public SubscriptionService subscriptionService(MembershipModule module) {
        return module.subscriptionService();
    }

    @Bean
    public CheckoutService checkoutService(MembershipModule module) {
        return module.checkoutService();
    }

    @Bean
    public AuditTrailListener auditTrailListener(MembershipModule module) {
        return module.auditTrailListener();
    }

    @Bean
    public AnalyticsListener analyticsListener(MembershipModule module) {
        return module.analyticsListener();
    }

    @Bean
    public UserRepository userRepository(MembershipModule module) {
        return module.userRepository();
    }

    @Bean
    public OrderRepository orderRepository(MembershipModule module) {
        return module.orderRepository();
    }
}
