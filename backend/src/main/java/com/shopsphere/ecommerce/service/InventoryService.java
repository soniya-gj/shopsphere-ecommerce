
package com.shopsphere.ecommerce.service;

import com.shopsphere.ecommerce.entity.CustomerOrder;
import com.shopsphere.ecommerce.entity.InventoryReservation;
import com.shopsphere.ecommerce.entity.Product;
import com.shopsphere.ecommerce.entity.ReservationStatus;
import com.shopsphere.ecommerce.repository.InventoryReservationRepository;
import com.shopsphere.ecommerce.repository.ProductRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class InventoryService {

    private final ProductRepository productRepository;
    private final InventoryReservationRepository reservationRepository;

    public InventoryService(
            ProductRepository productRepository,
            InventoryReservationRepository reservationRepository
    ) {
        this.productRepository = productRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public void reserveInventory(CustomerOrder order) {

        for (var orderItem : order.getItems()) {

            Long productId = orderItem.getProduct().getId();

            Product product = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found: " + productId
                    ));

            int requestedQuantity = orderItem.getQuantity();

            if (requestedQuantity <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid product quantity"
                );
            }

            if (product.getStockQuantity() < requestedQuantity) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient inventory for product: " + productId
                );
            }

            product.setStockQuantity(
                    product.getStockQuantity() - requestedQuantity
            );

            reservationRepository.save(
                    new InventoryReservation(
                            order,
                            product,
                            requestedQuantity
                    )
            );
        }
    }

    @Transactional
    public void releaseInventory(Long orderId) {

        List<InventoryReservation> reservations =
                reservationRepository.findByCustomerOrderIdAndStatus(
                        orderId,
                        ReservationStatus.ACTIVE
                );

        for (InventoryReservation reservation : reservations) {

            Product product = productRepository.findByIdForUpdate(
                    reservation.getProduct().getId()
            ).orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found"
            ));

            product.setStockQuantity(
                    product.getStockQuantity() + reservation.getQuantity()
            );

            reservation.release();
        }
    }

    @Transactional
    public void consumeReservations(Long orderId) {

        List<InventoryReservation> reservations =
                reservationRepository.findByCustomerOrderIdAndStatus(
                        orderId,
                        ReservationStatus.ACTIVE
                );

        reservations.forEach(InventoryReservation::consume);
    }
}
