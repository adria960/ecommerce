package com.ecommerce.event;

import com.ecommerce.service.OrderSagaService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryResultEventConsumer {

    private final OrderSagaService orderSagaService;

    public InventoryResultEventConsumer(
            OrderSagaService orderSagaService) {

        this.orderSagaService = orderSagaService;
    }

    @KafkaListener(topics = "inventory-result")
    public void consume(InventoryResultEvent event) {

        orderSagaService.handleInventoryResult(event);
    }
}