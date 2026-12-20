package br.com.odevpedro.foundation.web.outbox;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OutboxProcessorTest {
    private final OutboxEventRepository repository = mock(OutboxEventRepository.class);
    private final OutboxEvent event = new OutboxEvent();

    @Test
    void leavesEventsPendingWithoutHandlers() {
        new OutboxProcessor(repository).processPendingEvents();
        verifyNoInteractions(repository);
    }

    @Test
    void retriesAfterFailureAndMarksProcessedOnlyAfterSuccess() {
        when(repository.findByProcessedAtIsNullOrderByCreatedAtAsc()).thenReturn(List.of(event));
        OutboxEventHandler handler = mock(OutboxEventHandler.class);
        doThrow(new IllegalStateException("broker unavailable")).doNothing().when(handler).handle(event);
        var processor = new OutboxProcessor(repository, List.of(handler));

        processor.processPendingEvents();
        assertNull(event.getProcessedAt());
        verify(repository, never()).save(event);

        processor.processPendingEvents();
        verify(handler, times(2)).handle(event);
        assertNotNull(event.getProcessedAt());
        verify(repository).save(event);
    }

    @Test
    void retriesTheWholeEventWhenTheSecondHandlerFails() {
        when(repository.findByProcessedAtIsNullOrderByCreatedAtAsc()).thenReturn(List.of(event));
        OutboxEventHandler first = mock(OutboxEventHandler.class);
        OutboxEventHandler second = mock(OutboxEventHandler.class);
        doThrow(new IllegalStateException("delivery failed")).doNothing().when(second).handle(event);
        var processor = new OutboxProcessor(repository, List.of(first, second));

        processor.processPendingEvents();
        assertNull(event.getProcessedAt());
        verify(repository, never()).save(event);

        processor.processPendingEvents();
        verify(first, times(2)).handle(event);
        verify(second, times(2)).handle(event);
        verify(repository).save(event);
        assertNotNull(event.getProcessedAt());
    }
}
