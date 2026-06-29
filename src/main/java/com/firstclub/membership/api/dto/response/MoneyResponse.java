package com.firstclub.membership.api.dto.response;

import com.firstclub.membership.domain.vo.Money;

import java.math.BigDecimal;

/** Serialised money: amount + currency. */
public record MoneyResponse(BigDecimal amount, String currency) {

    public static MoneyResponse of(Money money) {
        return money == null ? null : new MoneyResponse(money.getAmount(), money.getCurrency());
    }
}
