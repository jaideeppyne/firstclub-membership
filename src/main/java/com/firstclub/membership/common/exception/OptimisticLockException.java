package com.firstclub.membership.common.exception;

/**
 * Raised when a concurrent writer modified an aggregate between read and write (its version
 * advanced underneath us). Surfacing this as a distinct type lets callers/APIs treat it as a
 * retryable conflict (HTTP 409) rather than a generic failure.
 */
public class OptimisticLockException extends DomainException {

    public OptimisticLockException(String entity, Object id) {
        super("CONCURRENT_MODIFICATION",
                "Concurrent modification detected for " + entity + " " + id + "; please retry");
    }
}
