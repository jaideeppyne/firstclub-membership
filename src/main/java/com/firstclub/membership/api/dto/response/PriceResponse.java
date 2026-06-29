package com.firstclub.membership.api.dto.response;

import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.pricing.PriceQuote;

import java.math.BigDecimal;

public record PriceResponse(
        TierLevel tier,
        BillingCycle billingCycle,
        MoneyResponse listPrice,
        BigDecimal commitmentDiscountPercent,
        MoneyResponse commitmentDiscount,
        MoneyResponse payable) {

    public static PriceResponse of(PriceQuote quote) {
        return new PriceResponse(
                quote.getTier(),
                quote.getBillingCycle(),
                MoneyResponse.of(quote.getListPrice()),
                quote.getCommitmentDiscountRate().getValue(),
                MoneyResponse.of(quote.getCommitmentDiscount()),
                MoneyResponse.of(quote.getPayable()));
    }
}
