package com.booknest.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * NotificationServiceApplication — Entry point for the Notification microservice. Port 8087.
 * CORS is handled ONLY by the API Gateway. No CORS config here.
 */
@SpringBootApplication
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
        System.out.println("BookNest Notification Service started on port 8087");
    }
}
