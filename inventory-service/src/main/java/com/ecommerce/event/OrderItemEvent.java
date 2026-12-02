package com.ecommerce.event;

public record OrderItemEvent(
        String skuCode,
        Integer quantity
) {
}