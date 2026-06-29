package com.firstclub.membership.api.controller;

import com.firstclub.membership.api.dto.response.PlanResponse;
import com.firstclub.membership.api.dto.response.PriceResponse;
import com.firstclub.membership.api.dto.response.TierResponse;
import com.firstclub.membership.domain.enums.BillingCycle;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.service.MembershipCatalogService;
import com.firstclub.membership.service.PricingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/** Read-only catalogue endpoints: the plans, tiers and pricing a user chooses from. */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Catalog", description = "Browse membership plans, tiers and pricing")
public class CatalogController {

    private final MembershipCatalogService catalogService;
    private final PricingService pricingService;

    public CatalogController(MembershipCatalogService catalogService, PricingService pricingService) {
        this.catalogService = catalogService;
        this.pricingService = pricingService;
    }

    @GetMapping("/plans")
    @Operation(summary = "List membership plans (billing cycles)")
    public List<PlanResponse> listPlans() {
        return catalogService.listPlans().stream().map(PlanResponse::of).collect(Collectors.toList());
    }

    @GetMapping("/tiers")
    @Operation(summary = "List membership tiers with their perks and qualification criteria")
    public List<TierResponse> listTiers() {
        return catalogService.listTiers().stream().map(TierResponse::of).collect(Collectors.toList());
    }

    @GetMapping("/tiers/{level}")
    @Operation(summary = "Get a single tier")
    public TierResponse getTier(@PathVariable TierLevel level) {
        return TierResponse.of(catalogService.getTier(level));
    }

    @GetMapping("/pricing")
    @Operation(summary = "Price a tier for a billing cycle (applies commitment discounts)")
    public PriceResponse price(@RequestParam TierLevel tier, @RequestParam BillingCycle billingCycle) {
        return PriceResponse.of(pricingService.quote(tier, billingCycle));
    }
}
