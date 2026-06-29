package com.firstclub.membership.common.exception;

/** Raised when a user who already holds an active membership attempts to subscribe again. */
public class DuplicateSubscriptionException extends DomainException {

    public DuplicateSubscriptionException(String userId) {
        super("DUPLICATE_SUBSCRIPTION", "User " + userId + " already has an active membership");
    }
}
