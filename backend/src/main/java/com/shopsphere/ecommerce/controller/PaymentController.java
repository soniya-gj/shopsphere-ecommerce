package com.shopsphere.ecommerce.controller;

import com.shopsphere.ecommerce.dto.request.VerifyPaymentRequest;
import com.shopsphere.ecommerce.dto.response.PaymentOrderResponse;
import com.shopsphere.ecommerce.dto.response.PaymentVerificationResponse;
import com.shopsphere.ecommerce.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/orders/{orderId}")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentOrderResponse createPaymentOrder(
            @PathVariable Long orderId,
            Authentication authentication
    ) {
        return paymentService.createPaymentOrder(
                orderId,
                authentication.getName()
        );
    }

    @PostMapping("/verify")
    public PaymentVerificationResponse verifyPayment(
            @Valid @RequestBody VerifyPaymentRequest request,
            Authentication authentication
    ) {
        return paymentService.verifyPayment(
                request,
                authentication.getName()
        );
    }
}