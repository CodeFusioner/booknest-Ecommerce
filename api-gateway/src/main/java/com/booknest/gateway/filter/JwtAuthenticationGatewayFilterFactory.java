package com.booknest.gateway.filter;

import com.booknest.gateway.config.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import java.util.List;

/**
 * JwtAuthenticationGatewayFilterFactory
 *
 * IMPORTANT NAMING RULE:
 * Spring Cloud Gateway finds filter factories by class name.
 * The class name MUST end with "GatewayFilterFactory".
 * The filter name used in application.yml is everything BEFORE "GatewayFilterFactory".
 *
 * So this class name "JwtAuthenticationGatewayFilterFactory"
 * maps to filter name "JwtAuthentication" in application.yml
 */
@Component
public class JwtAuthenticationGatewayFilterFactory
        extends AbstractGatewayFilterFactory<JwtAuthenticationGatewayFilterFactory.Config> {

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Routes that do NOT require a JWT token.
     * Any request whose path STARTS WITH one of these is forwarded without checking.
     */
    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/register",
            "/api/auth/login",
            "/api/auth/refresh",
            "/api/auth/validate",
            "/api/auth/oauth",
            "/api/reviews/book",
            "/swagger-ui",
            "/swagger-ui.html",
            "/v3/api-docs",
            "/api-docs",
            "/webjars",
            "/swagger-resources"
    );

    /**
     * Routes that require ADMIN role.
     * Any request whose path STARTS WITH one of these is rejected for non-admin users.
     */
    private static final List<String> ADMIN_PATHS = List.of(
            "/api/auth/users",
            "/api/cart/all",
            "/api/orders/all",
            "/api/orders/analytics",
            "/api/wallet/all",
            "/api/reviews/all",
            "/api/notifications/all",
            "/api/wishlist/all"
    );

    public JwtAuthenticationGatewayFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();

            // Step 1: Skip token check for public routes
            if (isPublicRequest(request)) {
                return chain.filter(exchange);
            }

            // Step 2: Check Authorization header exists
            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                return sendUnauthorizedResponse(exchange,
                        "Missing Authorization header. Please login first.");
            }

            // Step 3: Extract token from "Bearer <token>"
            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return sendUnauthorizedResponse(exchange,
                        "Invalid Authorization header. Format must be: Bearer <token>");
            }

            String token = authHeader.substring(7); // Remove "Bearer " prefix

            // Step 4: Validate the token
            if (!jwtUtil.validateToken(token)) {
                return sendUnauthorizedResponse(exchange,
                        "JWT token is invalid or expired. Please login again.");
            }

            // Extract claims from the validated token
            String userId = jwtUtil.extractUserId(token);
            String email = jwtUtil.extractEmail(token);
            String role = jwtUtil.extractRole(token);

            // Step 4a: Reject non-admin users attempting to access admin-only routes
            if (isAdminRequest(request) && !"ADMIN".equals(role)) {
                return sendForbiddenResponse(exchange, "Admin role is required for this operation.");
            }

            // Step 5: Token is valid — extract user info and forward as headers
            // Downstream services can read X-User-Id, X-User-Email, X-User-Role
            // without needing to validate the token themselves
            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-Id",    userId)
                    .header("X-User-Email", email)
                    .header("X-User-Role",  role)
                    .build();

            return chain.filter(exchange.mutate().request(modifiedRequest).build());
        };
    }

    /**
     * Returns true if the request is publicly accessible without a JWT.
     * GET requests to /api/books (except analytics) are public.
     * All paths in PUBLIC_PATHS are always public.
     */
    private boolean isPublicRequest(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();
        if (path.startsWith("/api/books") && HttpMethod.GET.equals(method) && !path.startsWith("/api/books/analytics")) {
            return true;
        }
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    /**
     * Returns true if the request requires ADMIN role.
     * Covers:
     * - Paths listed in ADMIN_PATHS
     * - PUT/DELETE on specific user routes (status update, delete user)
     * - All non-GET operations on /api/books (create, update, delete)
     * - PUT/DELETE on specific order routes (status update, delete order)
     * - Approving a review
     */
    private boolean isAdminRequest(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        // Check static admin path prefixes
        if (ADMIN_PATHS.stream().anyMatch(path::startsWith)) {
            return true;
        }

        // Admin-only: update status or delete a specific user
        if (path.matches("/api/auth/user/\\d+/status") || path.matches("/api/auth/user/\\d+$")) {
            return HttpMethod.PUT.equals(method) || HttpMethod.DELETE.equals(method);
        }

        // Admin-only: any write operation on books (POST, PUT, DELETE)
        if (path.startsWith("/api/books")) {
            return !HttpMethod.GET.equals(method);
        }

        // Admin-only: update status or delete a specific order
        if (path.matches("/api/orders/\\d+/status") || path.matches("/api/orders/\\d+$")) {
            return HttpMethod.PUT.equals(method) || HttpMethod.DELETE.equals(method);
        }

        // Admin-only: approve a review
        if (path.matches("/api/reviews/\\d+/approve")) {
            return true;
        }

        return false;
    }

    /**
     * Writes a 401 Unauthorized JSON response and terminates the request.
     * Used when the JWT is missing, malformed, or expired.
     */
    private Mono<Void> sendUnauthorizedResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json");
        String body = "{\"error\":\"Unauthorized\",\"message\":\"" + message + "\"}";
        org.springframework.core.io.buffer.DataBuffer buffer =
                response.bufferFactory().wrap(body.getBytes());
        return response.writeWith(Mono.just(buffer));
    }

    /**
     * Writes a 403 Forbidden JSON response and terminates the request.
     * Used when the user is authenticated but lacks the required ADMIN role.
     */
    private Mono<Void> sendForbiddenResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.FORBIDDEN);
        response.getHeaders().add("Content-Type", "application/json");
        String body = "{\"error\":\"Forbidden\",\"message\":\"" + message + "\"}";
        org.springframework.core.io.buffer.DataBuffer buffer =
                response.bufferFactory().wrap(body.getBytes());
        return response.writeWith(Mono.just(buffer));
    }

    public static class Config {
        // Empty — no extra config needed for this filter
    }
}