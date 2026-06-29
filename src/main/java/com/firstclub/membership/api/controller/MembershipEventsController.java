package com.firstclub.membership.api.controller;

import com.firstclub.membership.api.dto.response.MembershipEventResponse;
import com.firstclub.membership.domain.event.listener.AuditTrailListener;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/** Exposes the per-user audit trail captured by the Observer-pattern audit listener. */
@RestController
@RequestMapping("/api/v1/users/{userId}/membership-events")
@Tag(name = "Membership Events", description = "Audit trail of membership domain events")
public class MembershipEventsController {

    private final AuditTrailListener auditTrailListener;

    public MembershipEventsController(AuditTrailListener auditTrailListener) {
        this.auditTrailListener = auditTrailListener;
    }

    @GetMapping
    @Operation(summary = "List the membership domain events recorded for the user")
    public List<MembershipEventResponse> events(@PathVariable String userId) {
        return auditTrailListener.eventsFor(userId).stream()
                .map(MembershipEventResponse::of)
                .collect(Collectors.toList());
    }
}
