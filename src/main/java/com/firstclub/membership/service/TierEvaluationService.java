package com.firstclub.membership.service;

import com.firstclub.membership.common.exception.EntityNotFoundException;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.model.MembershipTier;
import com.firstclub.membership.domain.model.Order;
import com.firstclub.membership.domain.model.User;
import com.firstclub.membership.domain.tier.UserActivitySnapshot;
import com.firstclub.membership.domain.vo.DateRange;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.repository.OrderRepository;
import com.firstclub.membership.repository.UserRepository;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Computes the tier a user qualifies for, by aggregating their recent order activity into a
 * {@link UserActivitySnapshot} and testing it against each tier's
 * {@link com.firstclub.membership.domain.tier.TierEligibilitySpecification}.
 *
 * <p>The service holds no qualification logic itself — it only assembles the snapshot and asks
 * the tiers. That keeps the (configurable) rules entirely inside the specifications.</p>
 */
public final class TierEvaluationService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final MembershipTierRepository tierRepository;
    private final Clock clock;
    private final int activityWindowDays;

    public TierEvaluationService(UserRepository userRepository, OrderRepository orderRepository,
                                 MembershipTierRepository tierRepository, Clock clock,
                                 int activityWindowDays) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.orderRepository = Objects.requireNonNull(orderRepository);
        this.tierRepository = Objects.requireNonNull(tierRepository);
        this.clock = Objects.requireNonNull(clock);
        this.activityWindowDays = activityWindowDays;
    }

    public TierEvaluationResult evaluate(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User", userId));

        Instant now = clock.instant();
        Instant since = now.minus(Duration.ofDays(activityWindowDays));
        DateRange window = DateRange.of(since, now);

        List<Order> activity = orderRepository.findActivityByUserSince(userId, since);
        Money totalSpend = Money.zero();
        for (Order order : activity) {
            totalSpend = totalSpend.add(order.getAmount());
        }

        UserActivitySnapshot snapshot = UserActivitySnapshot.builder()
                .userId(userId)
                .orderCount(activity.size())
                .totalSpend(totalSpend)
                .cohorts(user.getCohorts())
                .window(window)
                .build();

        List<TierEvaluationResult.TierQualification> breakdown = new ArrayList<>();
        TierLevel eligible = TierLevel.lowest();
        for (MembershipTier tier : tierRepository.findAllOrderedByRank()) {
            boolean qualifies = tier.qualifies(snapshot);
            breakdown.add(new TierEvaluationResult.TierQualification(
                    tier.getLevel(), qualifies, tier.getEligibility().describe()));
            if (qualifies && tier.getLevel().getRank() >= eligible.getRank()) {
                eligible = tier.getLevel();
            }
        }

        return new TierEvaluationResult(eligible, snapshot, breakdown);
    }
}
