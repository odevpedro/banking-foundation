package br.com.odevpedro.foundation.web.outbox;

@FunctionalInterface
public interface OutboxEventHandler {
    void handle(OutboxEvent event);
}
