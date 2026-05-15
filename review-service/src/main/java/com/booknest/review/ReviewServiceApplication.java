package com.booknest.review;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ReviewServiceApplication — Entry point for the Review microservice. Port 8086.
 * CORS is handled ONLY by the API Gateway. No CORS config here.
 */
@SpringBootApplication
public class ReviewServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReviewServiceApplication.class, args);
        System.out.println("✅ BookNest Review Service started on port 8086");
    }
}
