
package com.shopsphere.ecommerce.repository;

import com.shopsphere.ecommerce.entity.CustomerOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findByUserEmailOrderByCreatedAtDesc(String email);

    Optional<CustomerOrder> findByIdAndUserEmail(Long id, String email);

    Page<CustomerOrder> findAllByOrderByCreatedAtDesc(Pageable pageable);
    @Query("""
    SELECT COUNT(DISTINCT o.id) > 0
    FROM CustomerOrder o
    JOIN o.items item
    WHERE o.user.email = :email
      AND item.product.id = :productId
      AND o.status = com.shopsphere.ecommerce.entity.OrderStatus.DELIVERED
""")
boolean hasCustomerPurchasedProduct(
        @Param("email") String email,
        @Param("productId") Long productId
);
}
