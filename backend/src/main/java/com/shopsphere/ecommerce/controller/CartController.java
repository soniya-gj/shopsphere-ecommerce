
package com.shopsphere.ecommerce.controller;

import com.shopsphere.ecommerce.dto.request.AddToCartRequest;
import com.shopsphere.ecommerce.dto.request.UpdateCartItemRequest;
import com.shopsphere.ecommerce.dto.response.CartResponse;
import com.shopsphere.ecommerce.service.CartService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<CartResponse> getCart(Authentication authentication) {
        return ResponseEntity.ok(
            cartService.getCart(authentication.getName())
        );
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
        Authentication authentication,
        @Valid @RequestBody AddToCartRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(cartService.addItem(authentication.getName(), request));
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<CartResponse> updateItem(
        Authentication authentication,
        @PathVariable Long productId,
        @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return ResponseEntity.ok(
            cartService.updateItem(
                authentication.getName(),
                productId,
                request.getQuantity()
            )
        );
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartResponse> removeItem(
        Authentication authentication,
        @PathVariable Long productId
    ) {
        return ResponseEntity.ok(
            cartService.removeItem(authentication.getName(), productId)
        );
    }

    @DeleteMapping
    public ResponseEntity<CartResponse> clearCart(
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            cartService.clearCart(authentication.getName())
        );
    }
}