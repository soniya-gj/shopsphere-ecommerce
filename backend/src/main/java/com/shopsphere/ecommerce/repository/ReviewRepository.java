
package com.shopsphere.ecommerce.repository;

import com.shopsphere.ecommerce.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByProductIdOrderByCreatedAtDesc(
            Long productId,
            Pageable pageable
    );

    Optional<Review> findByIdAndUserEmail(Long id, String email);

    boolean existsByUserIdAndProductId(Long userId, Long productId);

    @Query("""
        SELECT AVG(r.rating)
        FROM Review r
        WHERE r.product.id = :productId
    """)
    BigDecimal calculateAverageRating(@Param("productId") Long productId);

    long countByProductId(Long productId);
}
