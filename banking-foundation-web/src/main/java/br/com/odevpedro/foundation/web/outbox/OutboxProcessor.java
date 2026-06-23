package br.com.odevpedro.foundation.web.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public class OutboxProcessor {

    private static final Logger log = LoggerFactory.getLogger(OutboxProcessor.class);

    private final OutboxEventRepository repository;

    public OutboxProcessor(OutboxEventRepository repository) {
        this.repository = repository;
    }

    @Scheduled(fixedDelayString = "#{@outboxProcessor.pollIntervalMs}")
    @Transactional
    public void processPendingEvents() {
        var pending = repository.findByProcessedAtIsNullOrderByCreatedAtAsc();
        for (var event : pending) {
            try {
                log.info("Processing outbox event: {} {} {}", event.getId(), event.getEventType(), event.getAggregateId());
                event.setProcessedAt(LocalDateTime.now());
                repository.save(event);
            } catch (Exception e) {
                log.error("Failed to process outbox event: {}", event.getId(), e);
            }
        }
    }
}
