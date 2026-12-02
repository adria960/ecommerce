package com.ecommerce.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "inventory_reservations")
public class InventoryReservation {

    @Id
    private String orderNumber;

    @Column(nullable = false)
    private boolean reserved;

    private String reason;

    @Column(nullable = false)
    private Instant createdAt;

    protected InventoryReservation() {
    }

    public InventoryReservation(
            String orderNumber,
            boolean reserved,
            String reason) {

        this.orderNumber = orderNumber;
        this.reserved = reserved;
        this.reason = reason;
        this.createdAt = Instant.now();
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public boolean isReserved() {
        return reserved;
    }

    public String getReason() {
        return reason;
    }
}