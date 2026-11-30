package com.ecommerce.outbox;

import com.ecommerce.event.OrderPlacedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, OrderPlacedEvent>
            kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OutboxPublisher(
            OutboxRepository outboxRepository,
            KafkaTemplate<String, OrderPlacedEvent>
                    kafkaTemplate,
            ObjectMapper objectMapper) {

        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelayString =
            "${outbox.publisher.delay-ms:5000}")
    public void publishPendingEvents() {

        List<OutboxEvent> events =
                outboxRepository
                        .findTop10ByStatusOrderByCreatedAtAsc(
                                OutboxStatus.PENDING);

        for (OutboxEvent event : events) {

            try {
                OrderPlacedEvent payload =
                        objectMapper.readValue(
                                event.getPayload(),
                                OrderPlacedEvent.class);

                // Wait for Kafka acknowledgement
                kafkaTemplate.send(
                        event.getTopic(),
                        event.getAggregateId(),
                        payload
                ).get(10, TimeUnit.SECONDS);

                // Mark as published only after acknowledgement
                event.markPublished();
                outboxRepository.save(event);

                log.info("Published outbox event: {}",
                        event.getId());

            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;

            } catch (Exception ex) {
                log.error(
                        "Failed to publish outbox event: {}",
                        event.getId(), ex);

                // Event remains PENDING
                // Retry on the next scheduled execution
                return;
            }
        }
    }
}