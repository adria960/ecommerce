package com.ecommerce.repository;

import com.ecommerce.model.InventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryReservationRepository
        extends JpaRepository<InventoryReservation, String> {
}