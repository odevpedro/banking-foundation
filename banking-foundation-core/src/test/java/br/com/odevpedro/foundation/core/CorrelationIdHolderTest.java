package br.com.odevpedro.foundation.core;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CorrelationIdHolderTest {

    @AfterEach
    void tearDown() {
        CorrelationIdHolder.clear();
    }

    @Test
    void shouldGenerateCorrelationIdWhenNoneSet() {
        String id = CorrelationIdHolder.get();
        assertNotNull(id);
    }

    @Test
    void shouldKeepSetValue() {
        CorrelationIdHolder.set("my-id");
        assertEquals("my-id", CorrelationIdHolder.get());
    }

    @Test
    void shouldRegenerateAfterClear() {
        CorrelationIdHolder.set("my-id");
        CorrelationIdHolder.clear();
        assertNotNull(CorrelationIdHolder.get());
        assertNotEquals("my-id", CorrelationIdHolder.get());
    }

    @Test
    void shouldNotOverwriteWithNull() {
        CorrelationIdHolder.set("my-id");
        CorrelationIdHolder.set(null);
        assertNotNull(CorrelationIdHolder.get());
    }
}
