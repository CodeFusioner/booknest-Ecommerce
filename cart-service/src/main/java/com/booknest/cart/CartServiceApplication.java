package com.booknest.cart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CartServiceApplication — Entry point for the Cart microservice. Port 8083.
 */
@SpringBootApplication
public class CartServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CartServiceApplication.class, args);
        System.out.println("✅ BookNest Cart Service started on port 8083");
    }
}
