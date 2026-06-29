package com.firstclub.membership.api.dto.response;

import com.firstclub.membership.domain.enums.Cohort;
import com.firstclub.membership.domain.model.User;

import java.util.Set;

public record UserResponse(String id, String name, String email, Set<Cohort> cohorts) {

    public static UserResponse of(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCohorts());
    }
}
