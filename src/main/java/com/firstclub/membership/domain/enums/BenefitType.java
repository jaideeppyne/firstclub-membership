package com.firstclub.membership.domain.enums;

/**
 * The catalogue of perk categories a tier can grant. Each concrete
 * {@code com.firstclub.membership.domain.benefit.Benefit} reports its {@code BenefitType},
 * which lets the rest of the system reason about perks without knowing their concrete class.
 *
 * <p>Adding a brand-new kind of perk is a two-step, open/closed change: add a value here and
 * add a {@code Benefit} implementation — no existing code needs to be modified.</p>
 */
public enum BenefitType {

    FREE_DELIVERY("Free delivery on eligible orders"),
    PERCENTAGE_DISCOUNT("Extra percentage discount on eligible items"),
    EXCLUSIVE_DEALS("Access to exclusive member-only deals"),
    EARLY_ACCESS("Early access to sales and launches"),
    PRIORITY_SUPPORT("Priority customer support");

    private final String description;

    BenefitType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
