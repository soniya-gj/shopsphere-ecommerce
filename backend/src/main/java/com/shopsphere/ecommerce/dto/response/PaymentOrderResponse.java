package com.shopsphere.ecommerce.dto.response;

import java.math.BigDecimal;

public class PaymentOrderResponse {

    private final String razorpayOrderId;
    private final Long shopSphereOrderId;
    private final String keyId;
    private final BigDecimal amount;
    private final Integer amountInPaise;
    private final String currency;
    private final String status;

    public PaymentOrderResponse(
            String razorpayOrderId,
            Long shopSphereOrderId,
            String keyId,
            BigDecimal amount,
            Integer amountInPaise,
            String currency,
            String status
    ) {
        this.razorpayOrderId = razorpayOrderId;
        this.shopSphereOrderId = shopSphereOrderId;
        this.keyId = keyId;
        this.amount = amount;
        this.amountInPaise = amountInPaise;
        this.currency = currency;
        this.status = status;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public Long getShopSphereOrderId() {
        return shopSphereOrderId;
    }

    public String getKeyId() {
        return keyId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Integer getAmountInPaise() {
        return amountInPaise;
    }

    public String getCurrency() {
        return currency;
    }

    public String getStatus() {
        return status;
    }
}