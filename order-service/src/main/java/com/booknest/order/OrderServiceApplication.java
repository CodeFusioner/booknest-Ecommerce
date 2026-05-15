package com.booknest.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * OrderServiceApplication — Entry point for the Order microservice. Port 8084.
 * CORS is handled ONLY by the API Gateway. No CORS config here.
 */
@SpringBootApplication
public class OrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
        System.out.println("✅ BookNest Order Service started on port 8084");
    }
}
