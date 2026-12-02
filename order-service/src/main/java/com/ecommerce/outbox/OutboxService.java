package com.ecommerce.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxService {

    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;

    public OutboxService(
            OutboxRepository repository,
            ObjectMapper objectMapper) {

        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void saveEvent(
            String eventId,
            String aggregateId,
            String topic,
            Object event) {

        try {
            String payload =
                    objectMapper.writeValueAsString(event);

            OutboxEvent outboxEvent = new OutboxEvent(
                    eventId,
                    aggregateId,
                    event.getClass().getSimpleName(),
                    topic,
                    payload
            );

            repository.save(outboxEvent);

        } catch (JsonProcessingException ex) {
            throw new IllegalStateException(
                    "Cannot serialize outbox event", ex);
        }
    }
}

/*
    Why Propagation.MANDATORY?
    It requires an existing database transaction.

    If a developer accidentally calls saveEvent() outside a transaction, Spring throws an exception.

    This helps enforce the main rule of Transactional Outbox: business changes and their corresponding events must be persisted together.

 */