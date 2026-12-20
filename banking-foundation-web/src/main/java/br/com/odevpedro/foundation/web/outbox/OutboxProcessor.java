package br.com.odevpedro.foundation.web.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public class OutboxProcessor {

    private static final Logger log = LoggerFactory.getLogger(OutboxProcessor.class);

    private final OutboxEventRepository repository;
    private final List<OutboxEventHandler> handlers;

    public OutboxProcessor(OutboxEventRepository repository) {
        this(repository, List.of());
    }

    public OutboxProcessor(OutboxEventRepository repository, List<OutboxEventHandler> handlers) {
        this.repository = repository;
        this.handlers = handlers;
    }

    @Scheduled(fixedDelayString = "${foundation.outbox.poll-interval-ms:5000}")
    @Transactional
    public void processPendingEvents() {
        if (handlers.isEmpty()) {
            return;
        }
        var pending = repository.findByProcessedAtIsNullOrderByCreatedAtAsc();
        for (var event : pending) {
            try {
                for (var handler : handlers) {
                    handler.handle(event);
                }
                event.setProcessedAt(LocalDateTime.now());
                repository.save(event);
            } catch (Exception e) {
                log.error("Failed to process outbox event: {}", event.getId(), e);
            }
        }
    }
}
