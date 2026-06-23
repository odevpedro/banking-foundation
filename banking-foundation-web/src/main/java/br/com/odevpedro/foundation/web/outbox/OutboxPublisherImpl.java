package br.com.odevpedro.foundation.web.outbox;

import org.springframework.transaction.annotation.Transactional;

public class OutboxPublisherImpl implements OutboxPublisher {

    private final OutboxEventRepository repository;

    public OutboxPublisherImpl(OutboxEventRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void publish(String aggregateType, String aggregateId, String eventType, String payload) {
        var event = new OutboxEvent(aggregateType, aggregateId, eventType, payload);
        repository.save(event);
    }
}
