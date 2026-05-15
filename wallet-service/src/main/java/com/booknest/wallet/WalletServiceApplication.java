package com.booknest.wallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * WalletServiceApplication — Entry point for the Wallet microservice. Port 8085.
 * CORS is handled ONLY by the API Gateway. No CORS config here.
 */
@SpringBootApplication
public class WalletServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(WalletServiceApplication.class, args);
        System.out.println("✅ BookNest Wallet Service started on port 8085");
    }
}
