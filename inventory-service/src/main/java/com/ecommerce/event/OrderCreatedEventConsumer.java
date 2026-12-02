package com.ecommerce.event;

import com.ecommerce.service.InventoryReservationService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderCreatedEventConsumer {

    private final InventoryReservationService
            reservationService;

    public OrderCreatedEventConsumer(
            InventoryReservationService reservationService) {

        this.reservationService = reservationService;
    }

    @KafkaListener(topics = "order-created")
    public void consume(OrderCreatedEvent event) {

        reservationService.reserveInventory(event);
    }
}