package com.firstclub.membership.bootstrap;

import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.Cohort;
import com.firstclub.membership.domain.enums.OrderStatus;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.model.User;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.service.OrderService;
import com.firstclub.membership.service.SubscriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds a small, illustrative dataset on startup and prints a "getting started" banner, so the
 * running API is immediately demoable. The catalogue (plans/tiers) is already seeded by
 * {@link MembershipModule}; here we add demo users, some order history and one subscription.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final OrderService orderService;
    private final SubscriptionService subscriptionService;

    public DataSeeder(UserRepository userRepository, OrderService orderService,
                      SubscriptionService subscriptionService) {
        this.userRepository = userRepository;
        this.orderService = orderService;
        this.subscriptionService = subscriptionService;
    }

    @Override
    public void run(String... args) {
        // Demo users with stable, readable ids referenced by the README curl examples.
        userRepository.save(User.builder().id("alice").name("Alice").email("alice@firstclub.io").build());
        userRepository.save(User.builder().id("bob-corp").name("Bob").email("bob@corp.io")
                .cohort(Cohort.CORPORATE).build());
        userRepository.save(User.builder().id("carol-vip").name("Carol").email("carol@vip.io")
                .cohort(Cohort.VIP_PARTNER).build());
        userRepository.save(User.builder().id("dave").name("Dave").email("dave@firstclub.io").build());

        // Dave has heavy recent activity -> qualifies for GOLD by orders + spend.
        for (int i = 0; i < 6; i++) {
            orderService.placeOrder("dave", Money.of(1500), OrderStatus.DELIVERED);
        }

        // Alice already holds an entry-level membership.
        subscriptionService.subscribe("alice", BillingCycle.MONTHLY, TierLevel.SILVER, true);

        printBanner();
    }

    private void printBanner() {
        log.info("\n"
                + "============================================================\n"
                + " FirstClub Membership is up.\n"
                + " Swagger UI : http://localhost:8080/swagger-ui.html\n"
                + " OpenAPI    : http://localhost:8080/v3/api-docs\n"
                + "------------------------------------------------------------\n"
                + " Demo users : alice (SILVER member), bob-corp (CORPORATE),\n"
                + "              carol-vip (VIP_PARTNER), dave (6 recent orders)\n"
                + " Try:\n"
                + "  curl localhost:8080/api/v1/tiers\n"
                + "  curl localhost:8080/api/v1/users/alice/membership\n"
                + "  curl localhost:8080/api/v1/users/dave/tier-eligibility\n"
                + "  curl -X POST localhost:8080/api/v1/users/dave/membership/sync-tier\n"
                + "============================================================");
    }
}
