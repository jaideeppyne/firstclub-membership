package com.firstclub.membership.service;

import com.firstclub.membership.common.IdGenerator;
import com.firstclub.membership.common.exception.EntityNotFoundException;
import com.firstclub.membership.domain.enums.Cohort;
import com.firstclub.membership.domain.model.User;
import com.firstclub.membership.repository.UserRepository;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Application service for registering and looking up users. */
public final class UserService {

    private final UserRepository userRepository;
    private final IdGenerator idGenerator;

    public UserService(UserRepository userRepository, IdGenerator idGenerator) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.idGenerator = Objects.requireNonNull(idGenerator);
    }

    public User register(String name, String email, Set<Cohort> cohorts) {
        User.Builder builder = User.builder()
                .id(idGenerator.nextId("USR"))
                .name(name)
                .email(email);
        if (cohorts != null) {
            cohorts.forEach(builder::cohort);
        }
        return userRepository.save(builder.build());
    }

    public User getUser(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User", userId));
    }

    public List<User> listUsers() {
        return userRepository.findAll();
    }
}
