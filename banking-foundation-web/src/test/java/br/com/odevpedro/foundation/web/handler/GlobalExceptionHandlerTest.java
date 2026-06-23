package br.com.odevpedro.foundation.web.handler;

import br.com.odevpedro.foundation.core.ApiResponse;
import br.com.odevpedro.foundation.core.exception.FoundationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldHandleFoundationException() {
        var ex = new FoundationException(422, "BUSINESS_RULE", "invalid data");
        ResponseEntity<ApiResponse<Void>> response = handler.handleFoundation(ex);

        assertEquals(422, response.getStatusCode().value());
        ApiResponse<Void> body = response.getBody();
        assertNotNull(body);
        assertEquals("BUSINESS_RULE", body.getError());
        assertEquals("invalid data", body.getMessage());
    }
}
