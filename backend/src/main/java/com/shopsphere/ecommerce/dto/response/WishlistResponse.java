package com.shopsphere.ecommerce.dto.response;

import java.util.List;

public class WishlistResponse {

    private Long wishlistId;
    private List<WishlistItemResponse> items;
    private Integer totalItems;

    public WishlistResponse(
        Long wishlistId,
        List<WishlistItemResponse> items,
        Integer totalItems
    ) {
        this.wishlistId = wishlistId;
        this.items = items;
        this.totalItems = totalItems;
    }

    public Long getWishlistId() {
        return wishlistId;
    }

    public List<WishlistItemResponse> getItems() {
        return items;
    }

    public Integer getTotalItems() {
        return totalItems;
    }
}