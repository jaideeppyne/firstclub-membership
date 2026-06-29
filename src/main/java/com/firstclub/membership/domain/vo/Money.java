package com.firstclub.membership.domain.vo;

import com.firstclub.membership.common.exception.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Immutable monetary value object: an amount paired with a currency.
 *
 * <p>Money is modelled as a value object (not a bare {@code BigDecimal}) so that currency is
 * never silently dropped, rounding is consistent, and illegal operations such as adding two
 * different currencies fail loudly. All instances are normalised to 2 decimal places using
 * banker's rounding ({@link RoundingMode#HALF_EVEN}). Every "mutating" operation returns a new
 * instance, so {@code Money} is safe to share across threads.</p>
 */
public final class Money implements Comparable<Money> {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_EVEN;
    public static final String DEFAULT_CURRENCY = "INR";

    private final BigDecimal amount;
    private final String currency;

    private Money(BigDecimal amount, String currency) {
        this.amount = amount.setScale(SCALE, ROUNDING);
        this.currency = currency;
    }

    public static Money of(BigDecimal amount, String currency) {
        if (amount == null) {
            throw new ValidationException("Money amount must not be null");
        }
        if (currency == null || currency.trim().isEmpty()) {
            throw new ValidationException("Money currency must not be blank");
        }
        return new Money(amount, currency);
    }

    public static Money of(double amount, String currency) {
        return of(BigDecimal.valueOf(amount), currency);
    }

    /** Convenience factory using the platform default currency. */
    public static Money of(double amount) {
        return of(BigDecimal.valueOf(amount), DEFAULT_CURRENCY);
    }

    public static Money zero(String currency) {
        return of(BigDecimal.ZERO, currency);
    }

    public static Money zero() {
        return zero(DEFAULT_CURRENCY);
    }

    public Money add(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.add(other.amount), currency);
    }

    public Money subtract(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.subtract(other.amount), currency);
    }

    public Money multiply(BigDecimal factor) {
        if (factor == null) {
            throw new ValidationException("Multiplication factor must not be null");
        }
        return new Money(this.amount.multiply(factor), currency);
    }

    public Money multiply(long factor) {
        return multiply(BigDecimal.valueOf(factor));
    }

    /** The smaller of the two amounts (currencies must match). */
    public Money min(Money other) {
        requireSameCurrency(other);
        return this.amount.compareTo(other.amount) <= 0 ? this : other;
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    public boolean isNegative() {
        return amount.signum() < 0;
    }

    public boolean isPositive() {
        return amount.signum() > 0;
    }

    public boolean isGreaterThanOrEqualTo(Money other) {
        requireSameCurrency(other);
        return this.amount.compareTo(other.amount) >= 0;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    private void requireSameCurrency(Money other) {
        Objects.requireNonNull(other, "other money must not be null");
        if (!this.currency.equals(other.currency)) {
            throw new ValidationException(
                    "Currency mismatch: " + this.currency + " vs " + other.currency);
        }
    }

    @Override
    public int compareTo(Money other) {
        requireSameCurrency(other);
        return this.amount.compareTo(other.amount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Money)) {
            return false;
        }
        Money money = (Money) o;
        return amount.compareTo(money.amount) == 0 && currency.equals(money.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount.stripTrailingZeros(), currency);
    }

    @Override
    public String toString() {
        return currency + " " + amount.toPlainString();
    }
}
