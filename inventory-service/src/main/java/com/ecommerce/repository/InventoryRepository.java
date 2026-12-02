package com.ecommerce.repository;

import com.ecommerce.model.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryRepository
        extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findBySkuCode(String skuCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
       SELECT i FROM Inventory i
       WHERE i.skuCode = :skuCode
       """)
    Optional<Inventory> findBySkuCodeForUpdate(
            @Param("skuCode") String skuCode);

    boolean existsBySkuCode(String skuCode);

    // This method is particularly important because Order Service will use our stock availability endpoint.
    // Spring Data JPA derives a query equivalent to checking:
    // WHERE sku_code = ? AND quantity >= ?
    boolean existsBySkuCodeAndQuantityGreaterThanEqual(
            String skuCode, Integer quantity);
}