
package com.shopsphere.ecommerce.repository;

import com.shopsphere.ecommerce.entity.InventoryReservation;
import com.shopsphere.ecommerce.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryReservationRepository
        extends JpaRepository<InventoryReservation, Long> {

    List<InventoryReservation> findByCustomerOrderId(Long orderId);

    List<InventoryReservation> findByCustomerOrderIdAndStatus(
            Long orderId,
            ReservationStatus status
    );

    boolean existsByCustomerOrderIdAndProductId(Long orderId, Long productId);
}
