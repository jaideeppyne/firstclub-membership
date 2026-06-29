package com.firstclub.membership.common.exception;

/**
 * Raised when a requested tier change is not a valid move — e.g. "upgrading" to the same or
 * a lower tier, or "downgrading" to a higher tier.
 */
public class TierTransitionException extends DomainException {

    public TierTransitionException(String message) {
        super("INVALID_TIER_TRANSITION", message);
    }
}
