package br.com.odevpedro.foundation.web.filter;

import br.com.odevpedro.foundation.core.FoundationConstants;
import br.com.odevpedro.foundation.web.idempotency.IdempotencyKey;
import br.com.odevpedro.foundation.web.idempotency.IdempotencyKeyRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class IdempotencyFilter extends OncePerRequestFilter {

    private final IdempotencyKeyRepository repository;
    private final String headerName;
    private final long ttlHours;

    public IdempotencyFilter(IdempotencyKeyRepository repository, String headerName, long ttlHours) {
        this.repository = repository;
        this.headerName = headerName;
        this.ttlHours = ttlHours;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getMethod().equalsIgnoreCase(HttpMethod.POST.name())
                && !request.getMethod().equalsIgnoreCase(HttpMethod.PATCH.name());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String idempotencyKey = request.getHeader(headerName);
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            chain.doFilter(request, response);
            return;
        }

        var cached = repository.findByKey(idempotencyKey);
        if (cached.isPresent()) {
            response.setStatus(cached.get().getStatusCode());
            response.setContentType("application/json");
            response.getWriter().write(cached.get().getResponseBody());
            return;
        }

        var requestWrapper = new ContentCachingRequestWrapper(request);
        var responseWrapper = new ContentCachingResponseWrapper(response);

        try {
            chain.doFilter(requestWrapper, responseWrapper);
        } finally {
            String body = new String(responseWrapper.getContentAsByteArray(), StandardCharsets.UTF_8);
            int status = responseWrapper.getStatus();

            if (status >= 200 && status < 300) {
                var entity = new IdempotencyKey(idempotencyKey, body, status, ttlHours);
                repository.save(entity);
            }

            responseWrapper.copyBodyToResponse();
        }
    }
}
