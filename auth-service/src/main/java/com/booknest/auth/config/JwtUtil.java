package com.booknest.auth.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================
 * JwtUtil - Utility class for JWT Token operations
 * =====================================================
 * 
 * Structure of a JWT:
 * header.payload.signature
 *
 * How it works:
 * 1. User logs in → server creates a JWT with user info → sends to client
 * 2. Client stores JWT and sends it in every request header
 * 3. Server validates the JWT → if valid, processes the request
 */
@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    @Value("${jwt.secret}")
    private String secret;

    /**
     * Token expiration time in milliseconds
     * Default: 86400000 = 24 hours
     */
    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * Get the signing key from the secret string.
     * HMAC-SHA256 is used to sign the token.
     */
    private Key getSigningKey() {
        // Convert the secret string to bytes and create a cryptographic key
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * Generate a JWT token for a user.
     * 
     * @param email  - user's email (used as the "subject" of the token)
     * @param userId - user's ID
     * @param role   - user's role (CUSTOMER or ADMIN)
     * @return JWT token string
     */
    public String generateToken(String email, Long userId, String role) {
        // Claims are the data we store inside the token (payload)
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);  // Store userId in token
        claims.put("role", role);      // Store role in token

        return Jwts.builder()
                .setClaims(claims)              // Add custom claims
                .setSubject(email)              // Subject = email
                .setIssuedAt(new Date())        // Token creation time
                .setExpiration(new Date(System.currentTimeMillis() + expiration)) // Expiry time
                .signWith(getSigningKey())       // Sign with our secret key
                .compact();                      // Build the token string
    }

    /**
     * Extract the email (subject) from a JWT token.
     */
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    /**
     * Extract the userId from a JWT token.
     */
    public Long extractUserId(String token) {
        Claims claims = extractAllClaims(token);
        return ((Number) claims.get("userId")).longValue();
    }

    /**
     * Extract the role from a JWT token.
     */
    public String extractRole(String token) {
        Claims claims = extractAllClaims(token);
        return (String) claims.get("role");
    }

    /**
     * Check if a JWT token is valid.
     * 
     * Validation checks:
     * 1. Token signature is correct (not tampered with)
     * 2. Token has not expired
     * 
     * @param token - the JWT token string
     * @return true if valid, false if invalid/expired
     */
    public boolean validateToken(String token) {
        try {
            // This throws an exception if the token is invalid or expired
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true; // Token is valid
        } catch (ExpiredJwtException e) {
            // Token has passed its expiration time
            log.warn("JWT token expired: {}", e.getMessage());
            return false;
        } catch (UnsupportedJwtException e) {
            log.warn("JWT token unsupported: {}", e.getMessage());
            return false;
        } catch (MalformedJwtException e) {
            // Token string is not a valid JWT format
            log.warn("JWT token malformed: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            log.warn("JWT token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Extract all claims from the token.
     * Claims = the data stored inside the JWT payload
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody(); // The payload/body of the JWT
    }

    /**
     * Check if the token is expired.
     */
    public boolean isTokenExpired(String token) {
        Date expirationDate = extractAllClaims(token).getExpiration();
        return expirationDate.before(new Date()); // True if expiry is before current time
    }
}
