package br.com.odevpedro.foundation.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider provider;

    @BeforeEach
    void setUp() {
        String secret = Base64.getEncoder().encodeToString("my-secret-key-which-is-long-enough-for-hmac-sha256".getBytes());
        provider = new JwtTokenProvider(secret, 3600000);
    }

    @Test
    void shouldCreateAndValidateToken() {
        var token = provider.createToken("user123", List.of("ROLE_USER"));
        assertNotNull(token);
        assertTrue(provider.validateToken(token));
    }

    @Test
    void shouldExtractSubject() {
        var token = provider.createToken("user123", List.of("ROLE_USER"));
        assertEquals("user123", provider.getSubject(token));
    }

    @Test
    void shouldExtractRoles() {
        var token = provider.createToken("user123", List.of("ROLE_USER", "ROLE_ADMIN"));
        var roles = provider.getRoles(token);
        assertTrue(roles.contains("ROLE_USER"));
        assertTrue(roles.contains("ROLE_ADMIN"));
    }

    @Test
    void shouldRejectInvalidToken() {
        assertFalse(provider.validateToken("invalid.token.here"));
    }

    @Test
    void shouldCreateTokenWithEmptyRoles() {
        var token = provider.createToken("user123", List.of());
        assertTrue(provider.validateToken(token));
        assertTrue(provider.getRoles(token).isEmpty());
    }
}
