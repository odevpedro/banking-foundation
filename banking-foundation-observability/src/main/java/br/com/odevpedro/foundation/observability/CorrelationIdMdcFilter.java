package br.com.odevpedro.foundation.observability;

import br.com.odevpedro.foundation.core.CorrelationIdHolder;
import br.com.odevpedro.foundation.core.FoundationConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class CorrelationIdMdcFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String correlationId = CorrelationIdHolder.get();
        MDC.put(FoundationConstants.CORRELATION_ID_MDC_KEY, correlationId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(FoundationConstants.CORRELATION_ID_MDC_KEY);
        }
    }
}
