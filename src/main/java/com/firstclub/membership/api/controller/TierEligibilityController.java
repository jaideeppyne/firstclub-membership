package com.firstclub.membership.api.controller;

import com.firstclub.membership.api.dto.response.TierEvaluationResponse;
import com.firstclub.membership.service.TierEvaluationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Explains which tier a user currently qualifies for, and why. */
@RestController
@RequestMapping("/api/v1/users/{userId}")
@Tag(name = "Tier Eligibility", description = "Evaluate activity-based tier qualification")
public class TierEligibilityController {

    private final TierEvaluationService tierEvaluationService;

    public TierEligibilityController(TierEvaluationService tierEvaluationService) {
        this.tierEvaluationService = tierEvaluationService;
    }

    @GetMapping("/tier-eligibility")
    @Operation(summary = "Evaluate the highest tier the user's recent activity qualifies them for")
    public TierEvaluationResponse evaluate(@PathVariable String userId) {
        return TierEvaluationResponse.of(tierEvaluationService.evaluate(userId));
    }
}
