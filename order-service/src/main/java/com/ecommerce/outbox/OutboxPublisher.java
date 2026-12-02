package com.ecommerce.outbox;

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
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxPublisher(
            OutboxRepository outboxRepository,
            KafkaTemplate<String, String> kafkaTemplate) {

        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelayString =
            "${outbox.publisher.delay-ms:5000}")
    public void publishPendingEvents() {

        List<OutboxEvent> events =
                outboxRepository
                        .findTop100ByStatusOrderByCreatedAtAsc(
                                OutboxStatus.PENDING);

        for (OutboxEvent event : events) {

            try {
                kafkaTemplate.send(
                        event.getTopic(),
                        event.getAggregateId(),
                        event.getPayload()
                ).get(10, TimeUnit.SECONDS);

                event.markPublished();
                outboxRepository.save(event);

                log.info("Published {}: {}",
                        event.getEventType(),
                        event.getId());

            } catch (InterruptedException ex) {

                Thread.currentThread().interrupt();
                return;

            } catch (Exception ex) {

                log.error(
                        "Failed to publish event: {}",
                        event.getId(), ex);

                return;
            }
        }
    }
}