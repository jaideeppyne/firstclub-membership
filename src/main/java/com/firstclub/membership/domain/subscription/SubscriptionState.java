package com.firstclub.membership.domain.subscription;

import com.firstclub.membership.common.exception.InvalidSubscriptionStateException;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierChangeReason;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.vo.DateRange;
import com.firstclub.membership.domain.vo.Money;

import java.time.Instant;

/**
 * The <b>State</b> abstraction governing a subscription's lifecycle. Each lifecycle state is a
 * singleton that knows which operations are legal and performs the corresponding transition on
 * the {@link Subscription}. Illegal operations default to throwing
 * {@link InvalidSubscriptionStateException}, so transition rules live in one place rather than
 * being duplicated as scattered status checks.
 */
public interface SubscriptionState {

    SubscriptionStatus status();

    default void activate(Subscription subscription, Instant when) {
        throw illegal(subscription, "activate");
    }

    default void cancel(Subscription subscription, Instant when) {
        throw illegal(subscription, "cancel");
    }

    default void renew(Subscription subscription, DateRange newPeriod, Money pricePaid, Instant when) {
        throw illegal(subscription, "renew");
    }

    default void changeTier(Subscription subscription, TierLevel newTier, TierChangeReason reason, Instant when) {
        throw illegal(subscription, "changeTier");
    }

    default void expire(Subscription subscription, Instant when) {
        throw illegal(subscription, "expire");
    }

    default InvalidSubscriptionStateException illegal(Subscription subscription, String operation) {
        return new InvalidSubscriptionStateException(subscription.getStatus(), operation);
    }
}
