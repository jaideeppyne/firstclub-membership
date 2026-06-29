package com.firstclub.membership.api.dto.response;

import com.firstclub.membership.domain.benefit.CheckoutQuote;

import java.util.ArrayList;
import java.util.List;

public record CheckoutQuoteResponse(
        MoneyResponse originalSubtotal,
        MoneyResponse totalDiscount,
        MoneyResponse deliveryFee,
        MoneyResponse payableTotal,
        boolean freeDelivery,
        List<String> appliedBenefits,
        List<String> unlockedPerks) {

    public static CheckoutQuoteResponse of(CheckoutQuote quote) {
        return new CheckoutQuoteResponse(
                MoneyResponse.of(quote.getOriginalSubtotal()),
                MoneyResponse.of(quote.getTotalDiscount()),
                MoneyResponse.of(quote.getDeliveryFee()),
                MoneyResponse.of(quote.getPayableTotal()),
                quote.isFreeDelivery(),
                new ArrayList<>(quote.getAppliedBenefits()),
                new ArrayList<>(quote.getUnlockedPerks()));
    }
}
