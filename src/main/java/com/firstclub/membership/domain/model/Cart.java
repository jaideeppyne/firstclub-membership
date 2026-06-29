package com.firstclub.membership.domain.model;

import com.firstclub.membership.common.exception.ValidationException;
import com.firstclub.membership.domain.vo.Money;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * An immutable snapshot of a shopping cart presented at checkout. Membership benefits are
 * evaluated against this snapshot to produce a {@code CheckoutQuote}.
 */
public final class Cart {

    private final List<CartLine> lines;
    private final Money baseDeliveryFee;
    private final String currency;

    public Cart(List<CartLine> lines, Money baseDeliveryFee) {
        if (lines == null || lines.isEmpty()) {
            throw new ValidationException("Cart must contain at least one line");
        }
        if (baseDeliveryFee == null || baseDeliveryFee.isNegative()) {
            throw new ValidationException("Cart baseDeliveryFee must be non-negative");
        }
        this.lines = Collections.unmodifiableList(new ArrayList<>(lines));
        this.baseDeliveryFee = baseDeliveryFee;
        this.currency = baseDeliveryFee.getCurrency();
    }

    /** Sum of every line total. */
    public Money subtotal() {
        Money total = Money.zero(currency);
        for (CartLine line : lines) {
            total = total.add(line.lineTotal());
        }
        return total;
    }

    /**
     * Sum of line totals whose category is in {@code categories}. An empty/blank set means
     * "all categories" and returns the full subtotal — this is how a percentage-discount
     * benefit expresses "applies to everything".
     */
    public Money subtotalForCategories(Set<String> categories) {
        if (categories == null || categories.isEmpty()) {
            return subtotal();
        }
        Money total = Money.zero(currency);
        for (CartLine line : lines) {
            if (categories.contains(line.getCategory())) {
                total = total.add(line.lineTotal());
            }
        }
        return total;
    }

    public List<CartLine> getLines() {
        return lines;
    }

    public Money getBaseDeliveryFee() {
        return baseDeliveryFee;
    }

    public String getCurrency() {
        return currency;
    }
}
