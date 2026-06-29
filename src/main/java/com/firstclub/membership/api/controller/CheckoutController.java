package com.firstclub.membership.api.controller;

import com.firstclub.membership.api.dto.request.CheckoutLineRequest;
import com.firstclub.membership.api.dto.request.CheckoutQuoteRequest;
import com.firstclub.membership.api.dto.response.CheckoutQuoteResponse;
import com.firstclub.membership.domain.model.Cart;
import com.firstclub.membership.domain.model.CartLine;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.service.CheckoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/** Prices a cart at checkout, applying the perks of the user's active membership tier. */
@RestController
@RequestMapping("/api/v1/users/{userId}/checkout")
@Tag(name = "Checkout", description = "Apply membership benefits to a cart")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping("/quote")
    @Operation(summary = "Price the cart with the member's tier benefits applied")
    public CheckoutQuoteResponse quote(@PathVariable String userId, @Valid @RequestBody CheckoutQuoteRequest request) {
        String currency = request.currencyOrDefault();
        List<CartLine> lines = request.lines().stream()
                .map(line -> toCartLine(line, currency))
                .collect(Collectors.toList());
        Cart cart = new Cart(lines, Money.of(request.baseDeliveryFee(), currency));
        return CheckoutQuoteResponse.of(checkoutService.priceCheckout(userId, cart));
    }

    private CartLine toCartLine(CheckoutLineRequest line, String currency) {
        return new CartLine(line.sku(), line.category(), Money.of(line.unitPrice(), currency), line.quantity());
    }
}
