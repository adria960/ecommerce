package com.ecommerce.repository;

import com.ecommerce.model.Order;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository
        extends JpaRepository<Order, Long> {

    List<Order> findByCustomerId(String customerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
       SELECT o FROM Order o
       WHERE o.orderNumber = :orderNumber
       """)
    Optional<Order> findByOrderNumberForUpdate(
            @Param("orderNumber") String orderNumber);
}