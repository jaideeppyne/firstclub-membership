package com.firstclub.membership.common.exception;

/**
 * Base type for all <em>expected</em> business-rule failures in the membership domain.
 *
 * <p>Carrying a stable {@link #getCode() machine-readable code} alongside the human message
 * lets the web layer translate domain failures into consistent API error responses without
 * the controllers needing to know about every concrete exception subtype.</p>
 */
public abstract class DomainException extends RuntimeException {

    private final String code;

    protected DomainException(String code, String message) {
        super(message);
        this.code = code;
    }

    protected DomainException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
