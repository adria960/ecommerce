package com.ecommerce.service;

import com.ecommerce.dto.*;
import com.ecommerce.event.OrderCreatedEvent;
import com.ecommerce.event.OrderItemEvent;
import com.ecommerce.mapper.OrderMapper;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderStatus;
import com.ecommerce.outbox.OutboxService;
import com.ecommerce.repository.OrderRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OrderPersistenceService {

    private static final Logger log =
            LoggerFactory.getLogger(OrderPersistenceService.class);

    private final OrderRepository orderRepository;
    private final OutboxService outboxService;

    public OrderPersistenceService(
            OrderRepository orderRepository,
            OutboxService outboxService) {

        this.orderRepository = orderRepository;
        this.outboxService = outboxService;
    }

    @Transactional
    public OrderResponse saveOrder(
            OrderRequest request,
            List<PricedOrderItem> pricedItems) {

        // 1. Create and initialize Order
        Order order = OrderMapper.toEntity(
                request, pricedItems);

        order.setOrderNumber(UUID.randomUUID().toString());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(Instant.now());
        order.setTotalAmount(calculateTotal(pricedItems));

        // 2. Save Order
        Order savedOrder = orderRepository.save(order);

        // 3. Prepare event items for inventory reservation
        List<OrderItemEvent> items =
                savedOrder.getItems()
                        .stream()
                        .map(item -> new OrderItemEvent(
                                item.getSkuCode(),
                                item.getQuantity()))
                        .toList();

        // 4. Create OrderCreatedEvent
        String eventId = UUID.randomUUID().toString();

        OrderCreatedEvent event = new OrderCreatedEvent(
                eventId,
                savedOrder.getOrderNumber(),
                items
        );

        // 5. Save OutboxEvent in the same transaction
        outboxService.saveEvent(
                eventId,
                savedOrder.getOrderNumber(),
                "order-created",
                event
        );

        log.info("Order and Outbox event prepared for commit: {}",
                savedOrder.getOrderNumber());

        // 6. Return response
        return OrderMapper.toResponse(savedOrder);
    }

    private BigDecimal calculateTotal(
            List<PricedOrderItem> items) {

        return items.stream()
                .map(item -> item.price().multiply(
                        BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
