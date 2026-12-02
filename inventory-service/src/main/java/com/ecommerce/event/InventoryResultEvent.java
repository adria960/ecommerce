package com.ecommerce.event;

public record InventoryResultEvent(String eventId, String orderNumber,
                                   boolean reserved, String reason) {}

