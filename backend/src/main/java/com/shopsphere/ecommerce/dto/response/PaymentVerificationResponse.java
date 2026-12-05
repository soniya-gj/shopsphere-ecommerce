package com.shopsphere.ecommerce.dto.response;

public class PaymentVerificationResponse {

    private final boolean successful;
    private final Long orderId;
    private final String razorpayPaymentId;
    private final String paymentStatus;
    private final String orderStatus;
    private final String message;

    public PaymentVerificationResponse(
            boolean successful,
            Long orderId,
            String razorpayPaymentId,
            String paymentStatus,
            String orderStatus,
            String message
    ) {
        this.successful = successful;
        this.orderId = orderId;
        this.razorpayPaymentId = razorpayPaymentId;
        this.paymentStatus = paymentStatus;
        this.orderStatus = orderStatus;
        this.message = message;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getRazorpayPaymentId() {
        return razorpayPaymentId;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public String getMessage() {
        return message;
    }
}