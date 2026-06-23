package br.com.odevpedro.foundation.web.filter;

import br.com.odevpedro.foundation.core.CorrelationIdHolder;
import br.com.odevpedro.foundation.core.FoundationConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class CorrelationIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String correlationId = request.getHeader(FoundationConstants.CORRELATION_ID_HEADER);
        CorrelationIdHolder.set(correlationId);
        response.setHeader(FoundationConstants.CORRELATION_ID_HEADER, CorrelationIdHolder.get());
        try {
            chain.doFilter(request, response);
        } finally {
            CorrelationIdHolder.clear();
        }
    }
}
