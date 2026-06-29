package com.firstclub.membership.api.dto.request;

import com.firstclub.membership.domain.enums.Cohort;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

/** Request body to register a new user. */
public record CreateUserRequest(
        @NotBlank String name,
        String email,
        List<Cohort> cohorts) {
}
