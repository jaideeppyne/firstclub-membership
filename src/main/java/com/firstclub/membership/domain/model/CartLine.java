package com.firstclub.membership.domain.model;

import com.firstclub.membership.common.exception.ValidationException;
import com.firstclub.membership.domain.vo.Money;

import java.util.Objects;

/** A single line in a shopping cart at checkout: a SKU, its category, unit price and quantity. */
public final class CartLine {

    private final String sku;
    private final String category;
    private final Money unitPrice;
    private final int quantity;

    public CartLine(String sku, String category, Money unitPrice, int quantity) {
        if (sku == null || sku.trim().isEmpty()) {
            throw new ValidationException("CartLine sku is required");
        }
        if (quantity <= 0) {
            throw new ValidationException("CartLine quantity must be positive");
        }
        if (unitPrice == null || unitPrice.isNegative()) {
            throw new ValidationException("CartLine unitPrice must be non-negative");
        }
        this.sku = sku;
        this.category = category == null ? "GENERAL" : category;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public Money lineTotal() {
        return unitPrice.multiply(quantity);
    }

    public String getSku() {
        return sku;
    }

    public String getCategory() {
        return category;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CartLine)) {
            return false;
        }
        CartLine that = (CartLine) o;
        return quantity == that.quantity
                && sku.equals(that.sku)
                && category.equals(that.category)
                && unitPrice.equals(that.unitPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sku, category, unitPrice, quantity);
    }
}
