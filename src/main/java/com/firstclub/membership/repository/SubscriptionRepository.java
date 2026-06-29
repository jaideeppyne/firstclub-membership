package com.firstclub.membership.repository;

import com.firstclub.membership.domain.subscription.Subscription;

import java.util.List;
import java.util.Optional;

/**
 * Persistence port for {@link Subscription}s.
 *
 * <p>{@link #save(Subscription)} performs an optimistic-concurrency check on the subscription's
 * {@code version}: if another writer has persisted a newer version in the meantime, it raises
 * {@code OptimisticLockException} instead of silently overwriting (lost update).</p>
 */
public interface SubscriptionRepository {

    Subscription save(Subscription subscription);

    Optional<Subscription> findById(String id);

    /** The user's single non-terminal (active or pending) membership, if any. */
    Optional<Subscription> findActiveByUserId(String userId);

    List<Subscription> findByUserId(String userId);

    List<Subscription> findAll();
}
