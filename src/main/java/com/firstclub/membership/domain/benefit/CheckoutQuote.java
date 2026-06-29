package com.firstclub.membership.domain.benefit;

import com.firstclub.membership.domain.vo.Money;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Immutable result of applying a member's benefits to a cart: the priced-out checkout.
 *
 * <p>It is assembled through the mutable {@link Builder}, which each {@link Benefit} contributes
 * to as it is applied. This keeps individual benefits decoupled from one another — they only
 * know how to add a discount, waive delivery, or unlock a perk, never the running totals.</p>
 */
public final class CheckoutQuote {

    private final Money originalSubtotal;
    private final Money totalDiscount;
    private final Money deliveryFee;
    private final Money payableTotal;
    private final boolean freeDelivery;
    private final List<String> appliedBenefits;
    private final Set<String> unlockedPerks;

    private CheckoutQuote(Builder b, Money totalDiscount, Money payableTotal) {
        this.originalSubtotal = b.originalSubtotal;
        this.totalDiscount = totalDiscount;
        this.deliveryFee = b.deliveryFee;
        this.payableTotal = payableTotal;
        this.freeDelivery = b.freeDelivery;
        this.appliedBenefits = Collections.unmodifiableList(new ArrayList<>(b.appliedBenefits));
        this.unlockedPerks = Collections.unmodifiableSet(new LinkedHashSet<>(b.unlockedPerks));
    }

    public Money getOriginalSubtotal() {
        return originalSubtotal;
    }

    public Money getTotalDiscount() {
        return totalDiscount;
    }

    public Money getDeliveryFee() {
        return deliveryFee;
    }

    public Money getPayableTotal() {
        return payableTotal;
    }

    public boolean isFreeDelivery() {
        return freeDelivery;
    }

    public List<String> getAppliedBenefits() {
        return appliedBenefits;
    }

    public Set<String> getUnlockedPerks() {
        return unlockedPerks;
    }

    public static Builder builder(Money originalSubtotal, Money baseDeliveryFee) {
        return new Builder(originalSubtotal, baseDeliveryFee);
    }

    /** Mutable accumulator that benefits write into; produces an immutable {@link CheckoutQuote}. */
    public static final class Builder {
        private final Money originalSubtotal;
        private Money totalDiscount;
        private Money deliveryFee;
        private boolean freeDelivery;
        private final List<String> appliedBenefits = new ArrayList<>();
        private final Set<String> unlockedPerks = new LinkedHashSet<>();

        private Builder(Money originalSubtotal, Money baseDeliveryFee) {
            this.originalSubtotal = originalSubtotal;
            this.totalDiscount = Money.zero(originalSubtotal.getCurrency());
            this.deliveryFee = baseDeliveryFee;
        }

        public Builder addDiscount(Money discount) {
            if (discount != null && discount.isPositive()) {
                this.totalDiscount = this.totalDiscount.add(discount);
            }
            return this;
        }

        public Builder waiveDelivery() {
            this.deliveryFee = Money.zero(originalSubtotal.getCurrency());
            this.freeDelivery = true;
            return this;
        }

        public Builder recordApplied(String description) {
            if (description != null) {
                this.appliedBenefits.add(description);
            }
            return this;
        }

        public Builder unlockPerk(String perk) {
            if (perk != null) {
                this.unlockedPerks.add(perk);
            }
            return this;
        }

        public CheckoutQuote build() {
            // Discount can never exceed the subtotal.
            Money cappedDiscount = totalDiscount.min(originalSubtotal);
            Money payable = originalSubtotal.subtract(cappedDiscount).add(deliveryFee);
            return new CheckoutQuote(this, cappedDiscount, payable);
        }
    }
}
