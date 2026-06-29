package com.firstclub.membership.domain.benefit;

import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.model.Cart;
import com.firstclub.membership.domain.model.CartLine;
import com.firstclub.membership.domain.vo.Money;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BenefitEngineTest {

    private final BenefitEngine engine = new BenefitEngine();

    private final List<Benefit> silverBenefits = Arrays.asList(
            Benefits.freeDeliveryAbove(Money.of(499)),
            Benefits.percentageDiscount(5));

    private CheckoutQuote price(Money unitPrice, Money delivery) {
        Cart cart = new Cart(Arrays.asList(new CartLine("SKU", "general", unitPrice, 1)), delivery);
        return engine.priceCheckout(new CheckoutContext("u", TierLevel.SILVER, cart), silverBenefits);
    }

    @Test
    void appliesFreeDeliveryAndDiscountAboveThreshold() {
        CheckoutQuote quote = price(Money.of(600), Money.of(50));
        assertTrue(quote.isFreeDelivery());
        assertEquals(Money.of(30), quote.getTotalDiscount());
        assertEquals(Money.of(570), quote.getPayableTotal());
    }

    @Test
    void chargesDeliveryBelowThresholdButStillDiscounts() {
        CheckoutQuote quote = price(Money.of(400), Money.of(50));
        assertFalse(quote.isFreeDelivery());
        assertEquals(Money.of(20), quote.getTotalDiscount());
        assertEquals(Money.of(430), quote.getPayableTotal()); // 400 - 20 + 50
    }

    @Test
    void categoryScopedDiscountOnlyAppliesToMatchingLines() {
        Cart cart = new Cart(Arrays.asList(
                new CartLine("TV", "electronics", Money.of(1000), 1),
                new CartLine("BOOK", "books", Money.of(500), 1)), Money.of(0));
        Benefit electronicsOnly = Benefits.percentageDiscount(10, "electronics");
        CheckoutQuote quote = engine.priceCheckout(
                new CheckoutContext("u", TierLevel.GOLD, cart), Arrays.asList(electronicsOnly));
        assertEquals(Money.of(100), quote.getTotalDiscount()); // 10% of 1000 only
    }
}
