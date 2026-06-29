package com.firstclub.membership.domain.vo;

import com.firstclub.membership.common.exception.ValidationException;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable percentage in the range [0, 100]. Encapsulating a percentage (instead of passing
 * raw doubles around) keeps the "divide by 100" detail in exactly one place and guarantees the
 * value is always valid.
 */
public final class Percentage {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final BigDecimal value;

    private Percentage(BigDecimal value) {
        this.value = value;
    }

    public static Percentage of(BigDecimal value) {
        if (value == null) {
            throw new ValidationException("Percentage value must not be null");
        }
        if (value.signum() < 0 || value.compareTo(HUNDRED) > 0) {
            throw new ValidationException("Percentage must be within [0, 100] but was " + value);
        }
        return new Percentage(value);
    }

    public static Percentage of(double value) {
        return of(BigDecimal.valueOf(value));
    }

    public static Percentage zero() {
        return new Percentage(BigDecimal.ZERO);
    }

    /** The monetary discount this percentage represents when applied to {@code base}. */
    public Money discountOn(Money base) {
        Objects.requireNonNull(base, "base money must not be null");
        return base.multiply(asFraction());
    }

    /** This percentage as a 0..1 fraction (e.g. 15% -> 0.15). */
    public BigDecimal asFraction() {
        return value.divide(HUNDRED);
    }

    public boolean isZero() {
        return value.signum() == 0;
    }

    public BigDecimal getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Percentage)) {
            return false;
        }
        return value.compareTo(((Percentage) o).value) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return value.toPlainString() + "%";
    }
}
