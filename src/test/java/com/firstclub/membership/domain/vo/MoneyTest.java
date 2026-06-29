package com.firstclub.membership.domain.vo;

import com.firstclub.membership.common.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoneyTest {

    @Test
    void addsAndSubtractsWithinSameCurrency() {
        Money sum = Money.of(100).add(Money.of(50.50));
        assertEquals(new BigDecimal("150.50"), sum.getAmount());
    }

    @Test
    void rejectsCurrencyMismatch() {
        assertThrows(ValidationException.class, () -> Money.of(100, "INR").add(Money.of(1, "USD")));
    }

    @Test
    void multipliesByFactor() {
        assertEquals(Money.of(2388), Money.of(199).multiply(12));
    }

    @Test
    void normalisesToTwoDecimalsWithBankersRounding() {
        assertEquals(new BigDecimal("2.02"), Money.of(2.025).getAmount());
    }

    @Test
    void comparisonsRespectAmount() {
        assertTrue(Money.of(100).isGreaterThanOrEqualTo(Money.of(100)));
        assertTrue(Money.of(101).isGreaterThanOrEqualTo(Money.of(100)));
        assertTrue(Money.of(5).subtract(Money.of(7)).isNegative());
    }
}
