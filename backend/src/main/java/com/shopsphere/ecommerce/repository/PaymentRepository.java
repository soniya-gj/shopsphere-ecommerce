package com.shopsphere.ecommerce.repository;

import com.shopsphere.ecommerce.entity.Payment;
import com.shopsphere.ecommerce.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);

    List<Payment> findByCustomerOrderIdOrderByCreatedAtDesc(
            Long customerOrderId
    );

    boolean existsByGatewayPaymentId(String gatewayPaymentId);

    boolean existsByCustomerOrderIdAndStatus(
            Long customerOrderId,
            PaymentStatus status
    );
}