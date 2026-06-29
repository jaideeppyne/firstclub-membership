package com.firstclub.membership.domain.benefit;

import com.firstclub.membership.common.exception.ValidationException;
import com.firstclub.membership.domain.enums.BenefitType;

/**
 * Grants early access to sales/launches, a configurable number of hours before they open to
 * the public. A "perk" benefit with no direct monetary effect on the current cart.
 */
public final class EarlyAccessBenefit implements Benefit {

    private final int hoursBeforePublic;

    public EarlyAccessBenefit(int hoursBeforePublic) {
        if (hoursBeforePublic <= 0) {
            throw new ValidationException("Early-access hours must be positive");
        }
        this.hoursBeforePublic = hoursBeforePublic;
    }

    @Override
    public BenefitType type() {
        return BenefitType.EARLY_ACCESS;
    }

    @Override
    public String describe() {
        return "Early access to sales " + hoursBeforePublic + "h before public";
    }

    @Override
    public void apply(CheckoutContext context, CheckoutQuote.Builder quote) {
        quote.unlockPerk("Early access (" + hoursBeforePublic + "h)")
                .recordApplied(describe());
    }

    public int getHoursBeforePublic() {
        return hoursBeforePublic;
    }
}
