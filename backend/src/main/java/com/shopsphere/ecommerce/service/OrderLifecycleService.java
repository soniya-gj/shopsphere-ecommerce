
package com.shopsphere.ecommerce.service;

import com.shopsphere.ecommerce.dto.request.UpdateOrderStatusRequest;
import com.shopsphere.ecommerce.dto.response.OrderTrackingResponse;
import com.shopsphere.ecommerce.entity.CustomerOrder;
import com.shopsphere.ecommerce.entity.OrderStatus;
import com.shopsphere.ecommerce.repository.OrderRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderLifecycleService {

    private final OrderRepository orderRepository;

    public OrderLifecycleService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderTrackingResponse> getCustomerOrders(String email) {
        return orderRepository.findByUserEmailOrderByCreatedAtDesc(email)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderTrackingResponse getCustomerOrder(
            Long orderId,
            String email
    ) {
        CustomerOrder order = orderRepository
                .findByIdAndUserEmail(orderId, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderTrackingResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toResponse);
    }

    @Transactional
    public OrderTrackingResponse updateOrderStatus(
            Long orderId,
            UpdateOrderStatusRequest request
    ) {
        CustomerOrder order = getOrder(orderId);

        OrderStatus currentStatus = order.getStatus();
        OrderStatus newStatus = request.getStatus();

        if (!isValidTransition(currentStatus, newStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid order status transition from "
                            + currentStatus + " to " + newStatus
            );
        }

        order.setStatus(newStatus);

        CustomerOrder savedOrder = orderRepository.save(order);

        return toResponse(savedOrder);
    }

    @Transactional
    public OrderTrackingResponse cancelOrder(
            Long orderId,
            String customerEmail
    ) {
        CustomerOrder order = orderRepository
                .findByIdAndUserEmail(orderId, customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only orders awaiting payment can be cancelled through this endpoint"
            );
        }

        order.setStatus(OrderStatus.CANCELLED);

        return toResponse(orderRepository.save(order));
    }

    private CustomerOrder getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));
    }

    private boolean isValidTransition(
            OrderStatus current,
            OrderStatus next
    ) {
        if (current == null || next == null || current == next) {
            return false;
        }

        return switch (current) {
            case PENDING_PAYMENT -> next == OrderStatus.CONFIRMED
                    || next == OrderStatus.CANCELLED;

            case CONFIRMED -> next == OrderStatus.PROCESSING
                    || next == OrderStatus.CANCELLED;

            case PROCESSING -> next == OrderStatus.SHIPPED;

            case SHIPPED -> next == OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };
    }

    private OrderTrackingResponse toResponse(CustomerOrder order) {
        return new OrderTrackingResponse(
                order.getId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedAt()
        );
    }
}
