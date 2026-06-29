package com.firstclub.membership.domain.benefit;

import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.domain.vo.Percentage;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Static factory for constructing configured {@link Benefit}s with readable, intention-revealing
 * call sites. Keeps tier/catalog configuration concise and centralises the "how to build a perk"
 * knowledge in one place (Factory pattern).
 */
public final class Benefits {

    private Benefits() {
    }

    public static Benefit freeDeliveryAbove(Money minOrderValue) {
        return new FreeDeliveryBenefit(minOrderValue);
    }

    public static Benefit freeDelivery() {
        return new FreeDeliveryBenefit(Money.zero());
    }

    public static Benefit percentageDiscount(double rate, String... categories) {
        Set<String> cats = new LinkedHashSet<>();
        if (categories != null) {
            for (String c : categories) {
                cats.add(c);
            }
        }
        return new PercentageDiscountBenefit(Percentage.of(rate), cats);
    }

    public static Benefit exclusiveDeals(String... coupons) {
        Set<String> set = new LinkedHashSet<>();
        if (coupons != null) {
            for (String c : coupons) {
                set.add(c);
            }
        }
        return new ExclusiveDealsBenefit(set);
    }

    public static Benefit earlyAccess(int hoursBeforePublic) {
        return new EarlyAccessBenefit(hoursBeforePublic);
    }

    public static Benefit prioritySupport() {
        return new PrioritySupportBenefit();
    }
}
