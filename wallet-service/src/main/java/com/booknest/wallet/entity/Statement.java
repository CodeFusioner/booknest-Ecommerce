package com.booknest.wallet.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * =====================================================
 * Statement Entity - A single wallet transaction record
 * =====================================================
 *
 * Every time money is added (DEPOSIT) or deducted (WITHDRAWAL),
 * a Statement record is created — providing a full audit trail.
 *
 * Uses @Getter/@Setter (not @Data) to prevent Lombok toString()
 * from traversing the @ManyToOne Wallet back-reference,
 * which would create Statement → Wallet → List<Statement> → Statement recursion.
 *
 * transactionType values:
 *   "DEPOSIT"    = customer topped up the wallet
 *   "WITHDRAWAL" = payment was deducted for an order
 */
@Entity
@Table(name = "statements")
@Getter
@Setter
@NoArgsConstructor
public class Statement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long statementId;

    /** "DEPOSIT" or "WITHDRAWAL" */
    @Column(nullable = false)
    private String transactionType;

    /** Amount moved — always positive; direction determined by transactionType */
    @Column(nullable = false)
    private Double amount;

    /** Timestamp set automatically on first persist */
    @Column(nullable = false)
    private LocalDateTime dateTime;

    /** For WITHDRAWAL: the orderId this payment was for (nullable for deposits) */
    private Long orderId;

    /** Human-readable note e.g. "Wallet top-up" or "Payment for Order #42" */
    private String transactionRemarks;

    /**
     * Back-reference to the owning Wallet.
     * @JsonIgnore: prevents Jackson serializing Wallet → statements → Statement → wallet (loop).
     * LAZY: don't load the entire Wallet just to read a single Statement.
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @PrePersist
    protected void onCreate() {
        dateTime = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Statement{id=" + statementId + ", type=" + transactionType +
               ", amount=" + amount + ", date=" + dateTime + "}";
    }
}
