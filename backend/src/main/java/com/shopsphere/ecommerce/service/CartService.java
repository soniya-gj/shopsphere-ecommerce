package com.shopsphere.ecommerce.service;

import com.shopsphere.ecommerce.dto.request.AddToCartRequest;
import com.shopsphere.ecommerce.dto.response.CartItemResponse;
import com.shopsphere.ecommerce.dto.response.CartResponse;
import com.shopsphere.ecommerce.entity.Cart;
import com.shopsphere.ecommerce.entity.CartItem;
import com.shopsphere.ecommerce.entity.Product;
import com.shopsphere.ecommerce.entity.User;
import com.shopsphere.ecommerce.exception.ConflictException;
import com.shopsphere.ecommerce.exception.ResourceNotFoundException;
import com.shopsphere.ecommerce.repository.CartItemRepository;
import com.shopsphere.ecommerce.repository.CartRepository;
import com.shopsphere.ecommerce.repository.ProductRepository;
import com.shopsphere.ecommerce.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(
        CartRepository cartRepository,
        CartItemRepository cartItemRepository,
        ProductRepository productRepository,
        UserRepository userRepository
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public CartResponse getCart(String email) {
        Cart cart = getOrCreateCart(email);
        return buildCartResponse(cart);
    }

    public CartResponse addItem(String email, AddToCartRequest request) {
        Cart cart = getOrCreateCart(email);

        Product product = productRepository.findById(request.getProductId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Product not found with id: " + request.getProductId()
            ));

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new ConflictException("This product is not available");
        }

        if (request.getQuantity() > product.getStockQuantity()) {
            throw new ConflictException("Requested quantity exceeds available stock");
        }

        CartItem item = cartItemRepository
            .findByCartIdAndProductId(cart.getId(), product.getId())
            .orElse(null);

        if (item == null) {
            item = new CartItem(cart, product, request.getQuantity());
        } else {
            int newQuantity = item.getQuantity() + request.getQuantity();

            if (newQuantity > product.getStockQuantity()) {
                throw new ConflictException("Requested quantity exceeds available stock");
            }

            item.setQuantity(newQuantity);
            item.setUnitPrice(product.getPrice());
        }

        cartItemRepository.save(item);
        return buildCartResponse(cart);
    }

    public CartResponse updateItem(
        String email,
        Long productId,
        Integer quantity
    ) {
        Cart cart = getOrCreateCart(email);

        CartItem item = cartItemRepository
            .findByCartIdAndProductId(cart.getId(), productId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Product is not present in your cart"
            ));

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Product not found with id: " + productId
            ));

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new ConflictException("This product is not available");
        }

        if (quantity > product.getStockQuantity()) {
            throw new ConflictException("Requested quantity exceeds available stock");
        }

        item.setQuantity(quantity);
        item.setUnitPrice(product.getPrice());

        cartItemRepository.save(item);
        return buildCartResponse(cart);
    }

    public CartResponse removeItem(String email, Long productId) {
        Cart cart = getOrCreateCart(email);

        CartItem item = cartItemRepository
            .findByCartIdAndProductId(cart.getId(), productId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Product is not present in your cart"
            ));

        cartItemRepository.delete(item);
        return buildCartResponse(cart);
    }

    public CartResponse clearCart(String email) {
        Cart cart = getOrCreateCart(email);
        cartItemRepository.deleteByCartId(cart.getId());
        return buildCartResponse(cart);
    }

    private Cart getOrCreateCart(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException(
                "User not found: " + email
            ));

        return cartRepository.findByUserId(user.getId())
            .orElseGet(() -> cartRepository.save(new Cart(user)));
    }

    private CartResponse buildCartResponse(Cart cart) {
        List<CartItemResponse> items = cartItemRepository
            .findByCartId(cart.getId())
            .stream()
            .map(this::toResponse)
            .toList();

        int totalItems = items.stream()
            .mapToInt(CartItemResponse::getQuantity)
            .sum();

        BigDecimal subtotal = items.stream()
            .map(CartItemResponse::getLineTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
            cart.getId(),
            items,
            totalItems,
            subtotal
        );
    }

    private CartItemResponse toResponse(CartItem item) {
        Product product = item.getProduct();

        BigDecimal lineTotal = item.getUnitPrice()
            .multiply(BigDecimal.valueOf(item.getQuantity()));

        return new CartItemResponse(
            item.getId(),
            product.getId(),
            product.getName(),
            product.getSku(),
            item.getQuantity(),
            item.getUnitPrice(),
            lineTotal
        );
    }
}