package com.shopsphere.ecommerce.controller;

import com.shopsphere.ecommerce.dto.response.WishlistResponse;
import com.shopsphere.ecommerce.service.WishlistService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public ResponseEntity<WishlistResponse> getWishlist(
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            wishlistService.getWishlist(authentication.getName())
        );
    }

    @PostMapping("/items/{productId}")
    public ResponseEntity<WishlistResponse> addProduct(
        Authentication authentication,
        @PathVariable Long productId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(
                wishlistService.addProduct(
                    authentication.getName(),
                    productId
                )
            );
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<WishlistResponse> removeProduct(
        Authentication authentication,
        @PathVariable Long productId
    ) {
        return ResponseEntity.ok(
            wishlistService.removeProduct(
                authentication.getName(),
                productId
            )
        );
    }

    @DeleteMapping
    public ResponseEntity<WishlistResponse> clearWishlist(
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            wishlistService.clearWishlist(authentication.getName())
        );
    }
}