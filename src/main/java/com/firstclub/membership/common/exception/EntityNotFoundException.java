package com.firstclub.membership.common.exception;

/** Raised when a referenced aggregate (user, plan, tier, subscription, order) does not exist. */
public class EntityNotFoundException extends DomainException {

    public EntityNotFoundException(String entity, Object id) {
        super("ENTITY_NOT_FOUND", entity + " not found: " + id);
    }

    public EntityNotFoundException(String message) {
        super("ENTITY_NOT_FOUND", message);
    }
}
