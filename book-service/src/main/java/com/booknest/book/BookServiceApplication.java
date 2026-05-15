package com.booknest.book;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * BookServiceApplication — Entry point for the Book/Catalog microservice.
 * Runs on port 8082.
 *
 * ⚠️  CORS is handled ONLY by the API Gateway (port 8080).
 * Do NOT add WebMvcConfigurer or @CrossOrigin here.
 * Having CORS in both places sends duplicate headers, which browsers block.
 */
@SpringBootApplication
public class BookServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookServiceApplication.class, args);
        System.out.println("✅ BookNest Book Service started on port 8082");
    }
}
