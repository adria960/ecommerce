package com.ecommerce.outbox;

import com.ecommerce.event.OrderPlacedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class OutboxService {

    private final OutboxRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OutboxService(
            OutboxRepository outboxEventRepository,
            ObjectMapper objectMapper) {

        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    // MANDATORY - It ensures that the Outbox operation executes inside an already existing transaction.
    @Transactional(propagation = Propagation.MANDATORY)
    public void saveOrderPlacedEvent(OrderPlacedEvent event) {

        try {
            String payload =
                    objectMapper.writeValueAsString(event);

            OutboxEvent outboxEvent = new OutboxEvent(
                    event.eventId(),
                    event.orderNumber(),
                    "OrderPlacedEvent",
                    "order-placed",
                    payload
            );
            log.info("outboxEvent {}", outboxEvent);

            outboxEventRepository.save(outboxEvent);

        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Could not serialize outbox event", e);
        }
    }
}

/*
    Why Propagation.MANDATORY?
    It ensures that the Outbox operation executes inside an already existing transaction.

    If someone invokes this method without an active transaction, Spring throws an exception.
    This prevents accidentally persisting the order and its event in separate transactions.
 */