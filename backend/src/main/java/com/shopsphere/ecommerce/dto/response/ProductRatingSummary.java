
package com.shopsphere.ecommerce.dto.response;

import java.math.BigDecimal;

public class ProductRatingSummary {

    private final Long productId;
    private final BigDecimal averageRating;
    private final Long totalReviews;

    public ProductRatingSummary(
            Long productId,
            BigDecimal averageRating,
            Long totalReviews
    ) {
        this.productId = productId;
        this.averageRating = averageRating;
        this.totalReviews = totalReviews;
    }

    public Long getProductId() {
        return productId;
    }

    public BigDecimal getAverageRating() {
        return averageRating;
    }

    public Long getTotalReviews() {
        return totalReviews;
    }
}
