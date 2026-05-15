package com.booknest.gateway.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    // Must be long enough to satisfy HMAC-SHA256's 256-bit minimum key length
    private static final String SECRET = "test-secret-key-that-is-long-enough-for-hs256-signing";

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // Inject the secret directly into the private field, simulating @Value("${jwt.secret}")
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET);
    }

    @Test
    void validatesAndExtractsClaimsFromToken() {
        // Build a well-formed, signed, non-expired token with known claims
        String token = Jwts.builder()
                .setClaims(Map.of("userId", 42L, "role", "ADMIN"))
                .setSubject("admin@booknest.test")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60_000)) // expires in 60 seconds
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes()))
                .compact();

        // Token should pass validation and all claims should match what was embedded above
        assertTrue(jwtUtil.validateToken(token));
        assertEquals("42", jwtUtil.extractUserId(token));
        assertEquals("ADMIN", jwtUtil.extractRole(token));
        assertEquals("admin@booknest.test", jwtUtil.extractEmail(token));
    }

    @Test
    void rejectsMalformedToken() {
        // A plain string is not a valid JWT — validateToken should return false, not throw
        assertFalse(jwtUtil.validateToken("not-a-jwt"));
    }
}