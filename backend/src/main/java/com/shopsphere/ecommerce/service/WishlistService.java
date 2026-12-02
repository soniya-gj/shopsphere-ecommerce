package com.shopsphere.ecommerce.service;

import com.shopsphere.ecommerce.dto.response.WishlistItemResponse;
import com.shopsphere.ecommerce.dto.response.WishlistResponse;
import com.shopsphere.ecommerce.entity.Product;
import com.shopsphere.ecommerce.entity.User;
import com.shopsphere.ecommerce.entity.Wishlist;
import com.shopsphere.ecommerce.entity.WishlistItem;
import com.shopsphere.ecommerce.exception.ConflictException;
import com.shopsphere.ecommerce.exception.ResourceNotFoundException;
import com.shopsphere.ecommerce.repository.ProductRepository;
import com.shopsphere.ecommerce.repository.UserRepository;
import com.shopsphere.ecommerce.repository.WishlistItemRepository;
import com.shopsphere.ecommerce.repository.WishlistRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public WishlistService(
        WishlistRepository wishlistRepository,
        WishlistItemRepository wishlistItemRepository,
        ProductRepository productRepository,
        UserRepository userRepository
    ) {
        this.wishlistRepository = wishlistRepository;
        this.wishlistItemRepository = wishlistItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public WishlistResponse getWishlist(String email) {
        Wishlist wishlist = getOrCreateWishlist(email);
        return buildWishlistResponse(wishlist);
    }

    public WishlistResponse addProduct(String email, Long productId) {
        Wishlist wishlist = getOrCreateWishlist(email);

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Product not found with id: " + productId
            ));

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new ConflictException(
                "Inactive products cannot be added to the wishlist"
            );
        }

        boolean alreadyExists =
            wishlistItemRepository.existsByWishlistIdAndProductId(
                wishlist.getId(),
                productId
            );

        if (alreadyExists) {
            return buildWishlistResponse(wishlist);
        }

        WishlistItem item = new WishlistItem(wishlist, product);
        wishlistItemRepository.save(item);

        return buildWishlistResponse(wishlist);
    }

    public WishlistResponse removeProduct(String email, Long productId) {
        Wishlist wishlist = getOrCreateWishlist(email);

        WishlistItem item = wishlistItemRepository
            .findByWishlistIdAndProductId(wishlist.getId(), productId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Product is not present in your wishlist"
            ));

        wishlistItemRepository.delete(item);

        return buildWishlistResponse(wishlist);
    }

    public WishlistResponse clearWishlist(String email) {
        Wishlist wishlist = getOrCreateWishlist(email);

        wishlistItemRepository.deleteByWishlistId(wishlist.getId());

        return buildWishlistResponse(wishlist);
    }

    private Wishlist getOrCreateWishlist(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException(
                "User not found: " + email
            ));

        return wishlistRepository.findByUserId(user.getId())
            .orElseGet(() -> wishlistRepository.save(new Wishlist(user)));
    }

    private WishlistResponse buildWishlistResponse(Wishlist wishlist) {
        List<WishlistItemResponse> items = wishlistItemRepository
            .findByWishlistId(wishlist.getId())
            .stream()
            .map(this::toResponse)
            .toList();

        return new WishlistResponse(
            wishlist.getId(),
            items,
            items.size()
        );
    }

    private WishlistItemResponse toResponse(WishlistItem item) {
        Product product = item.getProduct();

        return new WishlistItemResponse(
            item.getId(),
            product.getId(),
            product.getName(),
            product.getSku(),
            product.getDescription(),
            product.getPrice(),
            Boolean.TRUE.equals(product.getActive()),
            item.getCreatedAt()
        );
    }
}