
package com.shopsphere.ecommerce.dto.response;

import com.shopsphere.ecommerce.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderTrackingResponse {

    private final Long orderId;
    private final OrderStatus status;
    private final BigDecimal totalAmount;
    private final LocalDateTime createdAt;

    public OrderTrackingResponse(
            Long orderId,
            OrderStatus status,
            BigDecimal totalAmount,
            LocalDateTime createdAt
    ) {
        this.orderId = orderId;
        this.status = status;
        this.totalAmount = totalAmount;
        this.createdAt = createdAt;
    }

    public Long getOrderId() {
        return orderId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
