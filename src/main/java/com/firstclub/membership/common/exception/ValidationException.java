package com.firstclub.membership.common.exception;

/** Raised when inputs violate an invariant (null, negative money, malformed request, ...). */
public class ValidationException extends DomainException {

    public ValidationException(String message) {
        super("VALIDATION_ERROR", message);
    }
}
