
package com.shopsphere.ecommerce.controller;

import com.shopsphere.ecommerce.dto.request.UpdateOrderStatusRequest;
import com.shopsphere.ecommerce.dto.response.OrderTrackingResponse;
import com.shopsphere.ecommerce.service.OrderLifecycleService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderLifecycleController {

    private final OrderLifecycleService orderLifecycleService;

    public OrderLifecycleController(
            OrderLifecycleService orderLifecycleService
    ) {
        this.orderLifecycleService = orderLifecycleService;
    }

    @GetMapping("/my-orders")
    public List<OrderTrackingResponse> getMyOrders(
            Authentication authentication
    ) {
        return orderLifecycleService.getCustomerOrders(
                authentication.getName()
        );
    }

    @GetMapping("/{orderId}")
    public OrderTrackingResponse getOrder(
            @PathVariable Long orderId,
            Authentication authentication
    ) {
        return orderLifecycleService.getCustomerOrder(
                orderId,
                authentication.getName()
        );
    }

    @PostMapping("/{orderId}/cancel")
    public OrderTrackingResponse cancelOrder(
            @PathVariable Long orderId,
            Authentication authentication
    ) {
        return orderLifecycleService.cancelOrder(
                orderId,
                authentication.getName()
        );
    }

    @GetMapping("/admin/all")
    public Page<OrderTrackingResponse> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be non-negative and size must be between 1 and 100"
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        return orderLifecycleService.getAllOrders(pageable);
    }

    @PatchMapping("/admin/{orderId}/status")
    @ResponseStatus(HttpStatus.OK)
    public OrderTrackingResponse updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        return orderLifecycleService.updateOrderStatus(
                orderId,
                request
        );
    }
}
