package com.firstclub.membership.service.concurrency;

import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Provides per-key mutual exclusion via <b>lock striping</b>.
 *
 * <p>Subscription mutations (subscribe / upgrade / downgrade / cancel / renew) must be serialised
 * <em>per user</em> so that two concurrent requests for the same member cannot, for example, both
 * create an "only" active subscription. A naive approach keeps one lock per user, which leaks
 * memory unboundedly; a single global lock kills throughput. Striping is the middle ground: a
 * fixed array of locks indexed by the key's hash, giving strong per-user serialisation with
 * bounded memory and good parallelism across different users.</p>
 */
public final class LockRegistry {

    private final ReentrantLock[] stripes;

    public LockRegistry() {
        this(64);
    }

    public LockRegistry(int stripeCount) {
        if (stripeCount <= 0) {
            throw new IllegalArgumentException("stripeCount must be positive");
        }
        this.stripes = new ReentrantLock[stripeCount];
        for (int i = 0; i < stripeCount; i++) {
            stripes[i] = new ReentrantLock();
        }
    }

    private ReentrantLock lockFor(String key) {
        int index = (key.hashCode() & 0x7fffffff) % stripes.length;
        return stripes[index];
    }

    /** Run {@code action} while holding the stripe lock for {@code key}, returning its result. */
    public <T> T executeExclusively(String key, Supplier<T> action) {
        ReentrantLock lock = lockFor(key);
        lock.lock();
        try {
            return action.get();
        } finally {
            lock.unlock();
        }
    }

    /** Run {@code action} while holding the stripe lock for {@code key}. */
    public void executeExclusively(String key, Runnable action) {
        executeExclusively(key, () -> {
            action.run();
            return null;
        });
    }
}
