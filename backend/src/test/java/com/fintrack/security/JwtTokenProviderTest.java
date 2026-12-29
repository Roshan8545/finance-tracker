package com.fintrack.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JwtTokenProvider Unit Tests")
class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private final String testSecret = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private final long expirationMs = 3600000; // 1 hour
    private final long refreshExpirationMs = 86400000; // 1 day

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider(testSecret, expirationMs, refreshExpirationMs);
    }

    @Test
    @DisplayName("Should generate valid JWT access token and extract claims correctly")
    void testGenerateAndParseToken() {
        UUID userId = UUID.randomUUID();
        String email = "john.doe@fintrack.local";
        List<String> roles = List.of("ROLE_USER");

        String token = jwtTokenProvider.generateAccessToken(userId, email, roles);
        assertNotNull(token);
        assertTrue(jwtTokenProvider.validateToken(token));

        assertEquals(email, jwtTokenProvider.getEmailFromToken(token));
        assertEquals(userId, jwtTokenProvider.getUserIdFromToken(token));
        assertEquals(roles, jwtTokenProvider.getRolesFromToken(token));
    }

    @Test
    @DisplayName("Should reject tampered or invalid token")
    void testRejectInvalidToken() {
        String invalidToken = "eyJhbGciOiJIUzUxMiJ9.invalid.payload.signature";
        assertFalse(jwtTokenProvider.validateToken(invalidToken));
    }

    @Test
    @DisplayName("Should reject expired token")
    void testRejectExpiredToken() {
        // Provider with -1 ms expiration so token is immediately expired
        JwtTokenProvider expiredProvider = new JwtTokenProvider(testSecret, -1000, refreshExpirationMs);
        String expiredToken = expiredProvider.generateAccessToken(UUID.randomUUID(), "expired@fintrack.local", List.of("ROLE_USER"));

        assertFalse(jwtTokenProvider.validateToken(expiredToken));
    }

    @Test
    @DisplayName("Should handle Base64 secret with whitespace or newlines")
    void testSecretWithWhitespace() {
        String paddedSecret = "  " + testSecret + "\r\n";
        JwtTokenProvider provider = new JwtTokenProvider(paddedSecret, expirationMs, refreshExpirationMs);
        String token = provider.generateAccessToken(UUID.randomUUID(), "space@fintrack.local", List.of("ROLE_USER"));
        assertTrue(provider.validateToken(token));
    }

    @Test
    @DisplayName("Should derive valid HMAC key from non-Base64 passphrase secret")
    void testNonBase64SecretDerivation() {
        JwtTokenProvider provider = new JwtTokenProvider("my-plain-render-secret-!@#$", expirationMs, refreshExpirationMs);
        String token = provider.generateAccessToken(UUID.randomUUID(), "plain@fintrack.local", List.of("ROLE_USER"));
        assertTrue(provider.validateToken(token));
    }
}
