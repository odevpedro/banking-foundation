package br.com.odevpedro.foundation.web.outbox;

public interface OutboxPublisher {

    void publish(String aggregateType, String aggregateId, String eventType, String payload);
}
