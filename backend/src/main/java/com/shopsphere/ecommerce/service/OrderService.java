package com.shopsphere.ecommerce.service;

import com.shopsphere.ecommerce.dto.request.CheckoutRequest;
import com.shopsphere.ecommerce.dto.response.OrderItemResponse;
import com.shopsphere.ecommerce.dto.response.OrderResponse;
import com.shopsphere.ecommerce.entity.Address;
import com.shopsphere.ecommerce.entity.Cart;
import com.shopsphere.ecommerce.entity.CartItem;
import com.shopsphere.ecommerce.entity.CustomerOrder;
import com.shopsphere.ecommerce.entity.OrderItem;
import com.shopsphere.ecommerce.entity.OrderStatus;
import com.shopsphere.ecommerce.entity.Product;
import com.shopsphere.ecommerce.entity.User;
import com.shopsphere.ecommerce.exception.ConflictException;
import com.shopsphere.ecommerce.exception.ResourceNotFoundException;
import com.shopsphere.ecommerce.repository.AddressRepository;
import com.shopsphere.ecommerce.repository.CartItemRepository;
import com.shopsphere.ecommerce.repository.CartRepository;
import com.shopsphere.ecommerce.repository.OrderRepository;
import com.shopsphere.ecommerce.repository.ProductRepository;
import com.shopsphere.ecommerce.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderService {

    // Shipping is free in this initial checkout implementation.
    // A configurable shipping policy can be introduced later.
    private static final BigDecimal SHIPPING_FEE = BigDecimal.ZERO;

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public OrderService(
        OrderRepository orderRepository,
        UserRepository userRepository,
        AddressRepository addressRepository,
        CartRepository cartRepository,
        CartItemRepository cartItemRepository,
        ProductRepository productRepository
    ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }
   @CacheEvict(
    cacheNames = {
        CacheConfig.PRODUCT_BY_ID,
        CacheConfig.PRODUCT_PAGES,
        CacheConfig.PRODUCT_SEARCH,
        CacheConfig.PRODUCTS_BY_CATEGORY,
        CacheConfig.ACTIVE_PRODUCTS
    },
    allEntries = true
)
    public OrderResponse checkout(
        String email,
        CheckoutRequest request
    ) {
        User user = getUser(email);

        Address address = addressRepository
            .findByIdAndUserId(request.getAddressId(), user.getId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Delivery address not found with id: " + request.getAddressId()
            ));

        Cart cart = cartRepository.findByUserId(user.getId())
            .orElseThrow(() -> new ConflictException(
                "Your shopping cart is empty"
            ));

        List<CartItem> cartItems =
            cartItemRepository.findByCartId(cart.getId());

        if (cartItems.isEmpty()) {
            throw new ConflictException("Your shopping cart is empty");
        }

        CustomerOrder order = new CustomerOrder();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING_PAYMENT);

        copyAddressSnapshot(address, order);

        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {
            Product product = productRepository.findById(
                cartItem.getProduct().getId()
            ).orElseThrow(() -> new ResourceNotFoundException(
                "Product not found with id: " + cartItem.getProduct().getId()
            ));

            validateProductAvailability(product, cartItem.getQuantity());

            // Re-read the current database price. Do not trust an old
            // cart price or a total calculated by the client.
            BigDecimal currentPrice = product.getPrice();

            OrderItem orderItem = new OrderItem(
                product,
                product.getName(),
                product.getSku(),
                cartItem.getQuantity(),
                currentPrice
            );

            order.addItem(orderItem);
            subtotal = subtotal.add(orderItem.getLineTotal());

            // Stock is deducted in the same transaction as order creation.
            product.setStockQuantity(
                product.getStockQuantity() - cartItem.getQuantity()
            );

            productRepository.save(product);
        }

        order.setSubtotal(subtotal);
        order.setShippingFee(SHIPPING_FEE);
        order.setTotalAmount(subtotal.add(SHIPPING_FEE));

        CustomerOrder savedOrder = orderRepository.saveAndFlush(order);

        // The cart is cleared only after the order has been persisted.
        cartItemRepository.deleteByCartId(cart.getId());

        return toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {
        User user = getUser(email);

        return orderRepository
            .findByUserIdOrderByCreatedAtDesc(user.getId())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(String email, Long orderId) {
        User user = getUser(email);

        CustomerOrder order = orderRepository
            .findByIdAndUserId(orderId, user.getId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Order not found with id: " + orderId
            ));

        return toResponse(order);
    }

    private User getUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException(
                "User not found: " + email
            ));
    }

    private void validateProductAvailability(
        Product product,
        Integer requestedQuantity
    ) {
        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new ConflictException(
                "Product is no longer available: " + product.getName()
            );
        }

        if (product.getStockQuantity() == null
            || product.getStockQuantity() < requestedQuantity) {
            throw new ConflictException(
                "Insufficient stock for product: " + product.getName()
            );
        }
    }

    private void copyAddressSnapshot(
        Address address,
        CustomerOrder order
    ) {
        order.setRecipientName(address.getRecipientName());
        order.setPhone(address.getPhone());
        order.setAddressLine1(address.getAddressLine1());
        order.setAddressLine2(address.getAddressLine2());
        order.setCity(address.getCity());
        order.setState(address.getState());
        order.setPostalCode(address.getPostalCode());
        order.setCountry(address.getCountry());
    }

    private OrderResponse toResponse(CustomerOrder order) {
        List<OrderItemResponse> items = order.getItems()
            .stream()
            .map(item -> new OrderItemResponse(
                item.getProduct().getId(),
                item.getProductName(),
                item.getSku(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal()
            ))
            .toList();

        return new OrderResponse(
            order.getId(),
            order.getOrderNumber(),
            order.getStatus(),
            items,
            order.getSubtotal(),
            order.getShippingFee(),
            order.getTotalAmount(),
            order.getRecipientName(),
            order.getPhone(),
            order.getAddressLine1(),
            order.getAddressLine2(),
            order.getCity(),
            order.getState(),
            order.getPostalCode(),
            order.getCountry(),
            order.getCreatedAt()
        );
    }
}