package com.firstclub.membership.api.controller;

import com.firstclub.membership.api.dto.request.PlaceOrderRequest;
import com.firstclub.membership.api.dto.response.OrderResponse;
import com.firstclub.membership.domain.vo.Money;
import com.firstclub.membership.service.OrderService;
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

/** Records shopping orders — the activity signal behind automatic tier qualification. */
@RestController
@RequestMapping("/api/v1/users/{userId}/orders")
@Tag(name = "Orders", description = "Record orders that drive tier qualification")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Record a shopping order for the user")
    public OrderResponse place(@PathVariable String userId, @Valid @RequestBody PlaceOrderRequest request) {
        Money amount = Money.of(request.amount(), request.currencyOrDefault());
        return OrderResponse.of(orderService.placeOrder(userId, amount, request.statusOrDefault()));
    }

    @GetMapping
    @Operation(summary = "List the user's orders")
    public List<OrderResponse> list(@PathVariable String userId) {
        return orderService.listOrders(userId).stream().map(OrderResponse::of).collect(Collectors.toList());
    }
}
