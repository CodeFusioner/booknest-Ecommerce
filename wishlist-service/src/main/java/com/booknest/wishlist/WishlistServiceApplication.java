package com.booknest.wishlist;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * WishlistServiceApplication — Entry point for the Wishlist microservice. Port 8088.
 * CORS is handled ONLY by the API Gateway. No CORS config here.
 */
@SpringBootApplication
public class WishlistServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(WishlistServiceApplication.class, args);
        System.out.println("✅ BookNest Wishlist Service started on port 8088");
    }
}
