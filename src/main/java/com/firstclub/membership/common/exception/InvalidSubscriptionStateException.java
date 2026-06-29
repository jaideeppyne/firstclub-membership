package com.firstclub.membership.common.exception;

import com.firstclub.membership.domain.enums.SubscriptionStatus;

/**
 * Raised by the subscription State machine when an operation is illegal for the current
 * lifecycle state (e.g. cancelling an already-cancelled subscription, or upgrading an
 * expired one).
 */
public class InvalidSubscriptionStateException extends DomainException {

    public InvalidSubscriptionStateException(SubscriptionStatus current, String operation) {
        super("INVALID_SUBSCRIPTION_STATE",
                "Operation '" + operation + "' is not allowed while subscription is " + current);
    }
}
