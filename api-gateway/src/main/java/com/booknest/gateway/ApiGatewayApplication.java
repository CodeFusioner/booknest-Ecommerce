package com.booknest.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

/**
 * =====================================================
 * ApiGatewayApplication - Entry point for the Gateway
 * =====================================================
 *
 * The API Gateway runs on port 8080 and acts as a reverse proxy.
 * All React frontend HTTP requests go to localhost:8080,
 * and the gateway routes them to the right microservice.
 *
 * This keeps the frontend simple – it only needs one base URL.
 *
 * Spring Cloud Gateway uses Project Reactor (reactive/non-blocking),
 * which is different from regular Spring MVC (blocking).
 * This means we use application.yml for routes, not @RequestMapping.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
        System.out.println("===========================================");
        System.out.println("  BookNest API Gateway started!");
        System.out.println("  All requests → http://localhost:8080");
        System.out.println("===========================================");
        System.out.println("  Route map:");
        System.out.println("  /api/auth/**          → :8081 (Auth)");
        System.out.println("  /api/books/**         → :8082 (Books)");
        System.out.println("  /api/cart/**          → :8083 (Cart)");
        System.out.println("  /api/orders/**        → :8084 (Orders)");
        System.out.println("  /api/wallet/**        → :8085 (Wallet)");
        System.out.println("  /api/reviews/**       → :8086 (Reviews)");
        System.out.println("  /api/notifications/** → :8087 (Notifications)");
        System.out.println("  /api/wishlist/**      → :8088 (Wishlist)");
        System.out.println("===========================================");
    }
}

/**
 * FallbackController - Called when a downstream service is unavailable.
 * Instead of showing a cryptic error, we return a friendly JSON message.
 */
@RestController
class FallbackController {

    @GetMapping("/fallback")
    public Map<String, String> fallback() {
        return Map.of(
            "status", "error",
            "message", "Service is temporarily unavailable. Please try again in a moment."
        );
    }
}
