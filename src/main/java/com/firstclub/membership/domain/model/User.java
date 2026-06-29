package com.firstclub.membership.domain.model;

import com.firstclub.membership.common.exception.ValidationException;
import com.firstclub.membership.domain.enums.Cohort;

import java.time.Instant;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * A shopper who may hold a membership. Cohort membership (student, corporate, ...) feeds the
 * tier-qualification rules. Constructed via {@link Builder} to keep the entity valid-by-design
 * and to avoid telescoping constructors.
 */
public final class User {

    private final String id;
    private final String name;
    private final String email;
    private final Set<Cohort> cohorts;
    private final Instant createdAt;

    private User(Builder b) {
        this.id = b.id;
        this.name = b.name;
        this.email = b.email;
        this.cohorts = b.cohorts.isEmpty()
                ? Collections.emptySet()
                : Collections.unmodifiableSet(EnumSet.copyOf(b.cohorts));
        this.createdAt = b.createdAt;
    }

    public boolean isInCohort(Cohort cohort) {
        return cohorts.contains(cohort);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Set<Cohort> getCohorts() {
        return cohorts;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String id;
        private String name;
        private String email;
        private final Set<Cohort> cohorts = EnumSet.noneOf(Cohort.class);
        private Instant createdAt = Instant.now();

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder cohort(Cohort cohort) {
            if (cohort != null) {
                this.cohorts.add(cohort);
            }
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public User build() {
            if (id == null || id.trim().isEmpty()) {
                throw new ValidationException("User id is required");
            }
            if (name == null || name.trim().isEmpty()) {
                throw new ValidationException("User name is required");
            }
            Objects.requireNonNull(createdAt, "createdAt");
            return new User(this);
        }
    }
}
