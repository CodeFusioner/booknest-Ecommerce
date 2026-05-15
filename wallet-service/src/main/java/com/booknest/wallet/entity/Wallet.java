package com.booknest.wallet.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

/**
 * Wallet Entity - Customer's e-wallet.
 * Uses @Getter/@Setter to prevent toString() infinite recursion
 * via Wallet ↔ Statement bidirectional relationship.
 */
@Entity
@Table(name = "wallets")
@Getter
@Setter
@NoArgsConstructor
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long walletId;

    /** The customer who owns this wallet (ID from auth-service) */
    @Column(nullable = false, unique = true)
    private Long userId;

    /** Current spendable balance in Indian Rupees */
    @Column(nullable = false)
    private Double currentBalance = 0.0;

    /**
     * All transactions (deposits and withdrawals).
     * cascade ALL + orphanRemoval: statements deleted when wallet is deleted.
     * LAZY fetch: only load statements when explicitly requested.
     */
    @OneToMany(mappedBy = "wallet", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Statement> statements = new ArrayList<>();

    @Override
    public String toString() {
        return "Wallet{walletId=" + walletId + ", userId=" + userId +
               ", balance=" + currentBalance + "}";
    }
}
