package com.booknest.gateway.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;

/**
 * JwtUtil - Validates JWT tokens at the Gateway level.
 *
 * The Gateway uses the SAME secret key as auth-service to verify
 * that the token was issued by our system and has not been tampered with.
 *
 * This stops unauthorized requests BEFORE they reach any microservice.
 */
@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    /**
     * Secret key injected from application.yml
     * Must be the same secret used by auth-service to CREATE the tokens.
     */
    @Value("${jwt.secret}")
    private String secret;

    /**
     * Get the signing key from the secret string.
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * Validate a JWT token.
     *
     * Checks:
     * 1. Token signature is valid (not tampered with)
     * 2. Token has not expired
     * 3. Token format is correct
     *
     * @param token - the JWT token string (without "Bearer " prefix)
     * @return true if valid, false if invalid or expired
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("Gateway rejected expired JWT: {}", e.getMessage());
            return false;
        } catch (UnsupportedJwtException e) {
            log.warn("Gateway rejected unsupported JWT: {}", e.getMessage());
            return false;
        } catch (MalformedJwtException e) {
            log.warn("Gateway rejected malformed JWT: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            log.warn("Gateway rejected invalid JWT: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Extract the user's email from the token.
     * Used to forward user identity to downstream services.
     */
    public String extractEmail(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /**
     * Extract the user's ID from the token.
     */
    public String extractUserId(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        return String.valueOf(claims.get("userId"));
    }

    /**
     * Extract the user's role from the token (CUSTOMER or ADMIN).
     */
    public String extractRole(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        return (String) claims.get("role");
    }
}
