package br.com.odevpedro.foundation.core;

public final class FoundationConstants {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    public static final String CORRELATION_ID_MDC_KEY = "correlationId";
    public static final String IDEMPOTENCY_KEY_HEADER = "X-Idempotency-Key";
    public static final String FOUNDATION_PREFIX = "foundation";
    public static final String DEFAULT_PAGE_SIZE = "20";

    private FoundationConstants() {}
}
