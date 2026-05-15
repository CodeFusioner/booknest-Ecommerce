package com.booknest.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * =====================================================
 * AuthServiceApplication - Main Entry Point
 * =====================================================
 * 
 * This is the starting point of the Auth microservice.
 * 
 * @SpringBootApplication combines:
 * - @Configuration: marks this as a Spring configuration class
 * - @EnableAutoConfiguration: tells Spring Boot to auto-configure beans
 * - @ComponentScan: tells Spring to scan for components in this package
 * 
 * When you run this class, Spring Boot starts an embedded Tomcat server
 * and makes this service available on port 8081 (configured in application.properties).
 */
@SpringBootApplication
public class AuthServiceApplication {

    /**
     * Main method - JVM starts here.
     * SpringApplication.run() bootstraps the entire Spring application.
     */
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
        System.out.println("======================================");
        System.out.println("  BookNest Auth Service Started!");
        System.out.println("  Running on: http://localhost:8081");
        System.out.println("======================================");
    }
}
