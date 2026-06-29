package com.firstclub.membership.common.exception;

/** Raised when a benefit/tier is mis-configured (e.g. a negative discount, or no policy). */
public class BenefitConfigurationException extends DomainException {

    public BenefitConfigurationException(String message) {
        super("BENEFIT_CONFIGURATION_ERROR", message);
    }
}
