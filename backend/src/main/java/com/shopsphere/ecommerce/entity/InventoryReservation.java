
package com.shopsphere.ecommerce.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "inventory_reservations",
    indexes = {
        @Index(name = "idx_reservation_order", columnList = "customer_order_id"),
        @Index(name = "idx_reservation_status", columnList = "status")
    },
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_reservation_order_product",
            columnNames = {"customer_order_id", "product_id"}
        )
    }
)
public class InventoryReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_order_id", nullable = false)
    private CustomerOrder customerOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime releasedAt;

    protected InventoryReservation() {
    }

    public InventoryReservation(
            CustomerOrder customerOrder,
            Product product,
            Integer quantity
    ) {
        this.customerOrder = customerOrder;
        this.product = product;
        this.quantity = quantity;
        this.status = ReservationStatus.ACTIVE;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public void release() {
        if (this.status == ReservationStatus.ACTIVE) {
            this.status = ReservationStatus.RELEASED;
            this.releasedAt = LocalDateTime.now();
        }
    }

    public void consume() {
        if (this.status != ReservationStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active reservations can be consumed"
            );
        }

        this.status = ReservationStatus.CONSUMED;
    }

    public Long getId() {
        return id;
    }

    public CustomerOrder getCustomerOrder() {
        return customerOrder;
    }

    public Product getProduct() {
        return product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getReleasedAt() {
        return releasedAt;
    }
}
