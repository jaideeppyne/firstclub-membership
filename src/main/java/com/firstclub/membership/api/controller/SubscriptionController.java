package com.firstclub.membership.api.controller;

import com.firstclub.membership.api.dto.request.ChangeTierRequest;
import com.firstclub.membership.api.dto.request.SubscribeRequest;
import com.firstclub.membership.api.dto.response.SubscriptionResponse;
import com.firstclub.membership.service.SubscriptionService;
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

import java.util.List;
import java.util.stream.Collectors;

/** The core membership lifecycle API: subscribe, view, upgrade, downgrade, renew, cancel. */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Subscriptions", description = "Subscribe and manage memberships")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping("/subscriptions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Subscribe a user to a plan (billing cycle) at a chosen tier")
    public SubscriptionResponse subscribe(@Valid @RequestBody SubscribeRequest request) {
        return SubscriptionResponse.of(subscriptionService.subscribe(
                request.userId(), request.billingCycle(), request.tier(), request.autoRenewOrDefault()));
    }

    @GetMapping("/users/{userId}/membership")
    @Operation(summary = "Get the user's current membership (tier, status and expiry)")
    public SubscriptionResponse current(@PathVariable String userId) {
        return SubscriptionResponse.of(subscriptionService.getCurrentMembership(userId));
    }

    @GetMapping("/users/{userId}/memberships")
    @Operation(summary = "Get the user's full membership history")
    public List<SubscriptionResponse> history(@PathVariable String userId) {
        return subscriptionService.listMemberships(userId).stream()
                .map(SubscriptionResponse::of)
                .collect(Collectors.toList());
    }

    @PostMapping("/users/{userId}/membership/upgrade")
    @Operation(summary = "Upgrade the membership to a higher tier")
    public SubscriptionResponse upgrade(@PathVariable String userId, @Valid @RequestBody ChangeTierRequest request) {
        return SubscriptionResponse.of(subscriptionService.upgrade(userId, request.tier()));
    }

    @PostMapping("/users/{userId}/membership/downgrade")
    @Operation(summary = "Downgrade the membership to a lower tier")
    public SubscriptionResponse downgrade(@PathVariable String userId, @Valid @RequestBody ChangeTierRequest request) {
        return SubscriptionResponse.of(subscriptionService.downgrade(userId, request.tier()));
    }

    @PostMapping("/users/{userId}/membership/renew")
    @Operation(summary = "Renew (extend) the membership for another billing cycle")
    public SubscriptionResponse renew(@PathVariable String userId) {
        return SubscriptionResponse.of(subscriptionService.renew(userId));
    }

    @PostMapping("/users/{userId}/membership/cancel")
    @Operation(summary = "Cancel the membership")
    public SubscriptionResponse cancel(@PathVariable String userId) {
        return SubscriptionResponse.of(subscriptionService.cancel(userId));
    }

    @PostMapping("/users/{userId}/membership/sync-tier")
    @Operation(summary = "Auto-qualify: promote the member if their activity has earned a higher tier")
    public SubscriptionResponse syncTier(@PathVariable String userId) {
        return SubscriptionResponse.of(subscriptionService.syncTierToEligibility(userId));
    }
}
