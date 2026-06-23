package br.com.odevpedro.foundation.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApiResponseTest {

    @Test
    void shouldCreateOkResponse() {
        var response = ApiResponse.ok("data");
        assertEquals(200, response.getStatusCode());
        assertNull(response.getError());
        assertEquals("data", response.getData());
    }

    @Test
    void shouldCreateErrorResponse() {
        var response = ApiResponse.error(400, "BAD_REQUEST", "invalid");
        assertEquals(400, response.getStatusCode());
        assertEquals("BAD_REQUEST", response.getError());
        assertEquals("invalid", response.getMessage());
        assertNull(response.getData());
    }

    @Test
    void shouldCreateCreatedResponse() {
        var response = ApiResponse.created("new");
        assertEquals(201, response.getStatusCode());
        assertEquals("new", response.getData());
    }

    @Test
    void shouldSupportNullData() {
        var response = ApiResponse.error(500, "ERR", "msg");
        assertNull(response.getData());
    }
}
