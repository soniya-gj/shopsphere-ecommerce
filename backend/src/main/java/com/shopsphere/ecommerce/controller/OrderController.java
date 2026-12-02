package com.shopsphere.ecommerce.controller;

import com.shopsphere.ecommerce.dto.request.CheckoutRequest;
import com.shopsphere.ecommerce.dto.response.OrderResponse;
import com.shopsphere.ecommerce.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(
        Authentication authentication,
        @Valid @RequestBody CheckoutRequest request
    ) {
        OrderResponse response = orderService.checkout(
            authentication.getName(),
            request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getMyOrders(
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            orderService.getMyOrders(authentication.getName())
        );
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getMyOrder(
        Authentication authentication,
        @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(
            orderService.getMyOrder(authentication.getName(), orderId)
        );
    }
}