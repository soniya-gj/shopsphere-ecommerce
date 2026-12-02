package com.shopsphere.ecommerce.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WishlistItemResponse {

    private Long id;
    private Long productId;
    private String productName;
    private String sku;
    private String description;
    private BigDecimal price;
    private boolean active;
    private LocalDateTime addedAt;

    public WishlistItemResponse(
        Long id,
        Long productId,
        String productName,
        String sku,
        String description,
        BigDecimal price,
        boolean active,
        LocalDateTime addedAt
    ) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.description = description;
        this.price = price;
        this.active = active;
        this.addedAt = addedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getSku() {
        return sku;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }
}