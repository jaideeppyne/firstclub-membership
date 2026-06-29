package com.firstclub.membership.domain.pricing;

import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.model.MembershipTier;
import com.firstclub.membership.domain.tier.TierSpecifications;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.domain.vo.Percentage;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StandardPricingStrategyTest {

    private final MembershipTier gold = MembershipTier.builder(TierLevel.GOLD)
            .monthlyPrice(Money.of(199))
            .eligibility(TierSpecifications.anyMember())
            .build();

    private PricingStrategy strategyWith(int monthly, int quarterly, int yearly) {
        Map<BillingCycle, Percentage> discounts = new EnumMap<>(BillingCycle.class);
        discounts.put(BillingCycle.MONTHLY, Percentage.of(monthly));
        discounts.put(BillingCycle.QUARTERLY, Percentage.of(quarterly));
        discounts.put(BillingCycle.YEARLY, Percentage.of(yearly));
        return new StandardPricingStrategy(discounts);
    }

    @Test
    void monthlyHasNoCommitmentDiscount() {
        PriceQuote quote = strategyWith(0, 5, 15).priceFor(gold, BillingCycle.MONTHLY);
        assertEquals(Money.of(199), quote.getListPrice());
        assertEquals(Money.of(199), quote.getPayable());
    }

    @Test
    void yearlyAppliesCommitmentDiscount() {
        PriceQuote quote = strategyWith(0, 5, 15).priceFor(gold, BillingCycle.YEARLY);
        assertEquals(Money.of(2388), quote.getListPrice());
        assertEquals(Money.of(358.20), quote.getCommitmentDiscount());
        assertEquals(Money.of(2029.80), quote.getPayable());
    }
}
