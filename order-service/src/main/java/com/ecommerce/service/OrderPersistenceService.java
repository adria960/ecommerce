package com.ecommerce.service;

import com.ecommerce.dto.*;
import com.ecommerce.event.OrderPlacedEvent;
import com.ecommerce.mapper.OrderMapper;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderStatus;
import com.ecommerce.outbox.OutboxService;
import com.ecommerce.repository.OrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OrderPersistenceService {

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

        // 3. Create OrderPlacedEvent
        OrderPlacedEvent event = new OrderPlacedEvent(
                UUID.randomUUID().toString(),
                savedOrder.getId(),
                savedOrder.getOrderNumber(),
                savedOrder.getCustomerId(),
                savedOrder.getTotalAmount(),
                savedOrder.getCreatedAt()
        );

        // 4. Save Outbox event within the same transaction
        outboxService.saveOrderPlacedEvent(event);

        // 5. Return response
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