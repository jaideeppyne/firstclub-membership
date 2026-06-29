package com.firstclub.membership.repository.inmemory;

import com.firstclub.membership.common.exception.OptimisticLockException;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.subscription.Subscription;
import com.firstclub.membership.repository.SubscriptionRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/**
 * Thread-safe in-memory {@link SubscriptionRepository} with optimistic concurrency control.
 *
 * <p>The store holds defensive copies, and {@link #save(Subscription)} uses the atomic
 * {@link ConcurrentMap#compute} primitive to perform a compare-and-set on the entity version:
 * the write only succeeds if the persisted version still matches the version the caller started
 * from. This prevents lost updates when two threads mutate the same subscription concurrently,
 * without holding any coarse global lock.</p>
 */
public final class InMemorySubscriptionRepository implements SubscriptionRepository {

    private final ConcurrentMap<String, Subscription> store = new ConcurrentHashMap<>();

    @Override
    public Subscription save(Subscription subscription) {
        Subscription[] persisted = new Subscription[1];
        store.compute(subscription.getId(), (id, existing) -> {
            if (existing != null && existing.getVersion() != subscription.getVersion()) {
                throw new OptimisticLockException("Subscription", id);
            }
            Subscription toStore = subscription.copy();
            toStore.incrementVersion();
            persisted[0] = toStore;
            return toStore;
        });
        return persisted[0].copy();
    }

    @Override
    public Optional<Subscription> findById(String id) {
        Subscription s = store.get(id);
        return s == null ? Optional.empty() : Optional.of(s.copy());
    }

    @Override
    public Optional<Subscription> findActiveByUserId(String userId) {
        return store.values().stream()
                .filter(s -> s.getUserId().equals(userId))
                .filter(s -> s.getStatus() == SubscriptionStatus.ACTIVE
                        || s.getStatus() == SubscriptionStatus.PENDING_ACTIVATION)
                .findFirst()
                .map(Subscription::copy);
    }

    @Override
    public List<Subscription> findByUserId(String userId) {
        return store.values().stream()
                .filter(s -> s.getUserId().equals(userId))
                .sorted(Comparator.comparing(Subscription::getCreatedAt))
                .map(Subscription::copy)
                .collect(Collectors.toList());
    }

    @Override
    public List<Subscription> findAll() {
        return store.values().stream()
                .map(Subscription::copy)
                .collect(Collectors.toList());
    }
}
