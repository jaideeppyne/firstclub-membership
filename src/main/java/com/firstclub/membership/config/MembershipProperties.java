package com.firstclub.membership.config;

import com.firstclub.membership.domain.enums.BillingCycle;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.EnumMap;
import java.util.Map;

/**
 * Externalised, type-safe configuration bound from {@code application.yml} under the
 * {@code membership} prefix. Keeping tunables (commitment discounts, the activity window) in
 * configuration is what makes pricing and qualification behaviour adjustable without code changes.
 */
@ConfigurationProperties(prefix = "membership")
public class MembershipProperties {

    private Pricing pricing = new Pricing();
    private TierEvaluation tierEvaluation = new TierEvaluation();

    public Pricing getPricing() {
        return pricing;
    }

    public void setPricing(Pricing pricing) {
        this.pricing = pricing;
    }

    public TierEvaluation getTierEvaluation() {
        return tierEvaluation;
    }

    public void setTierEvaluation(TierEvaluation tierEvaluation) {
        this.tierEvaluation = tierEvaluation;
    }

    public static class Pricing {
        /** Percentage discount applied per billing cycle to reward longer commitments. */
        private Map<BillingCycle, Integer> commitmentDiscounts = new EnumMap<>(BillingCycle.class);

        public Map<BillingCycle, Integer> getCommitmentDiscounts() {
            return commitmentDiscounts;
        }

        public void setCommitmentDiscounts(Map<BillingCycle, Integer> commitmentDiscounts) {
            this.commitmentDiscounts = commitmentDiscounts;
        }
    }

    public static class TierEvaluation {
        /** Rolling window, in days, over which order activity is aggregated for qualification. */
        private int activityWindowDays = 30;

        public int getActivityWindowDays() {
            return activityWindowDays;
        }

        public void setActivityWindowDays(int activityWindowDays) {
            this.activityWindowDays = activityWindowDays;
        }
    }
}
