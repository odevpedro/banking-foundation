package br.com.odevpedro.foundation.web.filter;

import br.com.odevpedro.foundation.core.CorrelationIdHolder;
import br.com.odevpedro.foundation.core.FoundationConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @Test
    void shouldPropagateCorrelationIdFromHeader() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader(FoundationConstants.CORRELATION_ID_HEADER, "incoming-id");
        var response = new MockHttpServletResponse();
        var capturedId = new AtomicReference<String>();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            capturedId.set(CorrelationIdHolder.get());
        });

        assertEquals("incoming-id", capturedId.get());
        assertEquals("incoming-id", response.getHeader(FoundationConstants.CORRELATION_ID_HEADER));
    }

    @Test
    void shouldGenerateCorrelationIdWhenHeaderMissing() throws Exception {
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();
        var capturedId = new AtomicReference<String>();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            capturedId.set(CorrelationIdHolder.get());
        });

        assertNotNull(capturedId.get());
        assertNotNull(response.getHeader(FoundationConstants.CORRELATION_ID_HEADER));
    }

    @Test
    void shouldClearHolderAfterChain() throws Exception {
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();
        var idInside = new AtomicReference<String>();
        var idAfter = new AtomicReference<String>();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            idInside.set(CorrelationIdHolder.get());
        });

        idAfter.set(CorrelationIdHolder.get());
        assertNotNull(idInside.get());
        assertNotEquals(idInside.get(), idAfter.get());
    }
}
