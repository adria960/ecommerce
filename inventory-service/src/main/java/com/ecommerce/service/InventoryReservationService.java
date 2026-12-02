package com.ecommerce.service;

import com.ecommerce.model.Inventory;
import com.ecommerce.model.InventoryReservation;
import com.ecommerce.event.OrderCreatedEvent;
import com.ecommerce.event.OrderItemEvent;
import com.ecommerce.event.InventoryResultEvent;
import com.ecommerce.repository.InventoryRepository;
import com.ecommerce.repository.InventoryReservationRepository;
import com.ecommerce.outbox.OutboxService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class InventoryReservationService {

    private final InventoryRepository inventoryRepository;
    private final InventoryReservationRepository
            reservationRepository;
    private final OutboxService outboxService;

    public InventoryReservationService(
            InventoryRepository inventoryRepository,
            InventoryReservationRepository reservationRepository,
            OutboxService outboxService) {

        this.inventoryRepository = inventoryRepository;
        this.reservationRepository = reservationRepository;
        this.outboxService = outboxService;
    }

    @Transactional
    public void reserveInventory(OrderCreatedEvent event) {

        // 1. Idempotency check
        if (reservationRepository.existsById(
                event.orderNumber())) {
            return;
        }

        // 2. Lock inventory rows in consistent order
        List<OrderItemEvent> items = event.items()
                .stream()
                .sorted(Comparator.comparing(
                        OrderItemEvent::skuCode))
                .toList();

        List<Inventory> lockedInventory = new ArrayList<>();

        // 3. Validate all items before changing stock
        for (OrderItemEvent item : items) {

            Inventory inventory = inventoryRepository
                    .findBySkuCodeForUpdate(item.skuCode())
                    .orElse(null);

            if (inventory == null ||
                    inventory.getQuantity() < item.quantity()) {

                saveResult(
                        event.orderNumber(),
                        false,
                        "Insufficient stock: " + item.skuCode()
                );

                return;
            }

            lockedInventory.add(inventory);
        }

        // 4. Reserve all requested inventory
        for (int i = 0; i < items.size(); i++) {

            Inventory inventory = lockedInventory.get(i);
            OrderItemEvent item = items.get(i);

            inventory.setQuantity(
                    inventory.getQuantity() - item.quantity()
            );
        }

        // 5. Save reservation and result event
        saveResult(event.orderNumber(), true, null);
    }

    private void saveResult(
            String orderNumber,
            boolean reserved,
            String reason) {

        InventoryReservation reservation =
                new InventoryReservation(
                        orderNumber, reserved, reason);

        reservationRepository.save(reservation);

        String eventId = UUID.randomUUID().toString();

        InventoryResultEvent result =
                new InventoryResultEvent(
                        eventId,
                        orderNumber,
                        reserved,
                        reason
                );

        outboxService.saveEvent(
                eventId,
                orderNumber,
                "inventory-result",
                result
        );
    }
}