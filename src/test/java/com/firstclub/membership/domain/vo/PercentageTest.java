package com.firstclub.membership.domain.vo;

import com.firstclub.membership.common.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PercentageTest {

    @Test
    void computesDiscountOnMoney() {
        assertEquals(Money.of(30), Percentage.of(5).discountOn(Money.of(600)));
    }

    @Test
    void rejectsOutOfRange() {
        assertThrows(ValidationException.class, () -> Percentage.of(101));
        assertThrows(ValidationException.class, () -> Percentage.of(-1));
    }

    @Test
    void zeroProducesNoDiscount() {
        assertEquals(Money.of(0), Percentage.zero().discountOn(Money.of(999)));
    }
}
