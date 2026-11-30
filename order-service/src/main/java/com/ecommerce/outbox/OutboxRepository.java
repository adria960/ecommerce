package com.ecommerce.outbox;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository
        extends JpaRepository<OutboxEvent, String> {

    List<OutboxEvent>
    findTop10ByStatusOrderByCreatedAtAsc(
            OutboxStatus status);
}


