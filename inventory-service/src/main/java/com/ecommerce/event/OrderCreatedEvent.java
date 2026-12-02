package com.ecommerce.event;

import java.util.List;

public record OrderCreatedEvent(
        String eventId,
        String orderNumber,
        List<OrderItemEvent> items
) {
}
