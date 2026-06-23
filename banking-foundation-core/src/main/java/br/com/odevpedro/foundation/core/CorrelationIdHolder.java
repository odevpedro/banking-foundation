package br.com.odevpedro.foundation.core;

import java.util.UUID;

public class CorrelationIdHolder {

    private static final ThreadLocal<String> CORRELATION_ID = new ThreadLocal<>();

    public static void set(String correlationId) {
        CORRELATION_ID.set(correlationId != null ? correlationId : generate());
    }

    public static String get() {
        String id = CORRELATION_ID.get();
        return id != null ? id : generate();
    }

    public static String generate() {
        return UUID.randomUUID().toString();
    }

    public static void clear() {
        CORRELATION_ID.remove();
    }

    private CorrelationIdHolder() {}
}
