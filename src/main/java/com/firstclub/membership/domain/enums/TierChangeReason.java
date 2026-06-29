package com.firstclub.membership.domain.enums;

/**
 * Why a subscription's tier changed. Surfaced on {@code TierChangedEvent} so that auditing,
 * analytics and notifications can distinguish a member-initiated change from an automatic,
 * activity-driven qualification.
 */
public enum TierChangeReason {
    /** Tier assigned when the subscription was first created. */
    INITIAL,
    /** Member explicitly moved to a higher tier. */
    UPGRADE,
    /** Member explicitly moved to a lower tier. */
    DOWNGRADE,
    /** System promoted the member after they met tier-qualification criteria. */
    AUTO_QUALIFICATION
}
