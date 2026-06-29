package com.firstclub.membership.api.controller;

import com.firstclub.membership.api.dto.request.CreateUserRequest;
import com.firstclub.membership.api.dto.response.UserResponse;
import com.firstclub.membership.domain.enums.Cohort;
import com.firstclub.membership.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Register and look up users (so a membership can be attached to them). */
@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "Register and look up users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new user")
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        Set<Cohort> cohorts = request.cohorts() == null ? new HashSet<>() : new HashSet<>(request.cohorts());
        return UserResponse.of(userService.register(request.name(), request.email(), cohorts));
    }

    @GetMapping
    @Operation(summary = "List all users")
    public List<UserResponse> list() {
        return userService.listUsers().stream().map(UserResponse::of).collect(Collectors.toList());
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get a user by id")
    public UserResponse get(@PathVariable String userId) {
        return UserResponse.of(userService.getUser(userId));
    }
}
