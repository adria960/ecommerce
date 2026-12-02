package com.ecommerce.service;

import com.ecommerce.model.Order;
import com.ecommerce.model.OrderStatus;
import com.ecommerce.event.InventoryResultEvent;
import com.ecommerce.event.OrderPlacedEvent;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.outbox.OutboxService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OrderSagaService {

    private final OrderRepository orderRepository;
    private final OutboxService outboxService;

    public OrderSagaService(
            OrderRepository orderRepository,
            OutboxService outboxService) {

        this.orderRepository = orderRepository;
        this.outboxService = outboxService;
    }

    @Transactional
    public void handleInventoryResult(
            InventoryResultEvent result) {

        Order order = orderRepository
                .findByOrderNumberForUpdate(
                        result.orderNumber())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Order not found: "
                                        + result.orderNumber()));

        // Ignore already processed results
        if (order.getStatus() != OrderStatus.PENDING) {
            return;
        }

        if (!result.reserved()) {

            order.setStatus(OrderStatus.CANCELLED);
            return;
        }

        // Confirm order
        order.setStatus(OrderStatus.CONFIRMED);

        // Create notification event
        String eventId = UUID.randomUUID().toString();

        OrderPlacedEvent event = new OrderPlacedEvent(
                eventId,
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerId(),
                order.getTotalAmount(),
                order.getCreatedAt()
        );

        outboxService.saveEvent(
                eventId,
                order.getOrderNumber(),
                "order-placed",
                event
        );
    }
}