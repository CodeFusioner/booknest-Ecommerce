package com.booknest.wallet.service;

import com.booknest.wallet.entity.Statement;
import com.booknest.wallet.entity.Wallet;
import com.booknest.wallet.repository.StatementRepository;
import com.booknest.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * =====================================================
 * WalletService - E-Wallet business logic
 * =====================================================
 *
 * Handles:
 * - Creating wallets for new users
 * - Depositing money (top-up)
 * - Withdrawing money (for orders)
 * - Transaction statement history
 *
 * IMPORTANT: All wallet operations are @Transactional
 * so partial failures (e.g., balance deducted but statement
 * not saved) are automatically rolled back.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class WalletService {

    private final WalletRepository walletRepository;
    private final StatementRepository statementRepository;

    /**
     * Create a new wallet for a user.
     * Called when a user registers for the first time.
     */
    public Wallet createWallet(Long userId) {
        // Don't create duplicate wallets
        if (walletRepository.existsByUserId(userId)) {
            throw new RuntimeException("Wallet already exists for user: " + userId);
        }
        Wallet wallet = new Wallet();
        wallet.setUserId(userId);
        wallet.setCurrentBalance(0.0);
        return walletRepository.save(wallet);
    }

    /**
     * Get a user's wallet. Creates one if it doesn't exist yet.
     * (Lazy initialization pattern)
     */
    public Wallet getWalletByUser(Long userId) {
        return walletRepository.findByUserId(userId)
                .orElseGet(() -> {
                    // Auto-create wallet on first access
                    Wallet w = new Wallet();
                    w.setUserId(userId);
                    w.setCurrentBalance(0.0);
                    return walletRepository.save(w);
                });
    }

    /**
     * Add money to wallet (top-up / deposit).
     *
     * @param userId  - whose wallet to top up
     * @param amount  - how much to add (must be positive)
     * @param remarks - e.g. "Wallet recharge via Razorpay"
     */
    public Wallet addMoney(Long userId, Double amount, String remarks) {
        if (amount <= 0) {
            throw new RuntimeException("Deposit amount must be greater than zero.");
        }

        Wallet wallet = getWalletByUser(userId);

        // Increase balance
        wallet.setCurrentBalance(wallet.getCurrentBalance() + amount);
        walletRepository.save(wallet);

        // Record this deposit as a Statement
        Statement stmt = new Statement();
        stmt.setTransactionType("DEPOSIT");
        stmt.setAmount(amount);
        stmt.setTransactionRemarks(remarks != null ? remarks : "Wallet top-up");
        stmt.setWallet(wallet);
        statementRepository.save(stmt);

        return wallet;
    }

    /**
     * Deduct money from wallet (payment for an order).
     *
     * @param userId  - whose wallet to debit
     * @param amount  - how much to deduct
     * @param orderId - which order this payment is for
     */
    public Wallet payMoney(Long userId, Double amount, Long orderId) {
        if (amount <= 0) {
            throw new RuntimeException("Payment amount must be greater than zero.");
        }

        Wallet wallet = getWalletByUser(userId);

        // Check sufficient balance BEFORE deducting
        if (wallet.getCurrentBalance() < amount) {
            throw new RuntimeException(
                "Insufficient wallet balance. Available: ₹" +
                wallet.getCurrentBalance() + ", Required: ₹" + amount
            );
        }

        // Deduct balance
        wallet.setCurrentBalance(wallet.getCurrentBalance() - amount);
        walletRepository.save(wallet);

        // Record this withdrawal as a Statement
        Statement stmt = new Statement();
        stmt.setTransactionType("WITHDRAWAL");
        stmt.setAmount(amount);
        stmt.setOrderId(orderId);
        stmt.setTransactionRemarks("Payment for Order #" + orderId);
        stmt.setWallet(wallet);
        statementRepository.save(stmt);

        return wallet;
    }

    /**
     * Get all transaction statements for a user's wallet.
     */
    @Transactional(readOnly = true)
    public List<Statement> getStatements(Long userId) {
        Wallet wallet = getWalletByUser(userId);
        return statementRepository.findByWallet_WalletIdOrderByDateTimeDesc(wallet.getWalletId());
    }

    /**
     * Get all wallets (Admin view).
     */
    @Transactional(readOnly = true)
    public List<Wallet> getAllWallets() {
        return walletRepository.findAll();
    }

    /**
     * Delete a wallet (when user is deleted).
     */
    public void deleteWallet(Long userId) {
        walletRepository.deleteByUserId(userId);
    }
}
