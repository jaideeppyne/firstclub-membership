package com.firstclub.membership.repository;

import com.firstclub.membership.domain.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Persistence port for {@link User}s. Defining repositories as interfaces (Repository pattern)
 * keeps the services oblivious to the storage technology — the in-memory implementation used
 * here can be swapped for JPA/Mongo/etc. without changing a line of business logic.
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(String id);

    List<User> findAll();
}
