
package com.shopsphere.ecommerce.repository;

import com.shopsphere.ecommerce.entity.CustomerOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findByUserEmailOrderByCreatedAtDesc(String email);

    Optional<CustomerOrder> findByIdAndUserEmail(Long id, String email);

    Page<CustomerOrder> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
