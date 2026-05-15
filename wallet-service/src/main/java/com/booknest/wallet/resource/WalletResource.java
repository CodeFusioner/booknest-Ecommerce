package com.booknest.wallet.resource;

import com.booknest.wallet.entity.Statement;
import com.booknest.wallet.entity.Wallet;
import com.booknest.wallet.dto.WalletDto.*;
import com.booknest.wallet.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * =====================================================
 * WalletResource - REST API for Wallet operations
 * =====================================================
 *
 * POST   /api/wallet/create/{userId}         → Create wallet
 * GET    /api/wallet/{userId}                → Get wallet + balance
 * POST   /api/wallet/{userId}/deposit        → Add money
 * POST   /api/wallet/{userId}/pay            → Pay for order
 * GET    /api/wallet/{userId}/statements     → Transaction history
 * GET    /api/wallet/all                     → All wallets (Admin)
 */
@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
public class WalletResource {

    private final WalletService walletService;

    @PostMapping("/create/{userId}")
    public ResponseEntity<Wallet> createWallet(@PathVariable Long userId,
                                               @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                               @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(walletService.createWallet(userId));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Wallet> getWallet(@PathVariable Long userId,
                                            @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                            @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(walletService.getWalletByUser(userId));
    }

    /**
     * Deposit money.
     * Body: { "amount": 500.0, "remarks": "Wallet recharge" }
     */
    @PostMapping("/{userId}/deposit")
    public ResponseEntity<Wallet> deposit(@PathVariable Long userId,
                                          @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                          @RequestHeader(value = "X-User-Role", required = false) String role,
                                          @Valid @RequestBody DepositRequest body) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(walletService.addMoney(userId, body.getAmount(), body.getRemarks()));
    }

    /**
     * Pay for an order from wallet.
     * Body: { "amount": 299.99, "orderId": 42 }
     */
    @PostMapping("/{userId}/pay")
    public ResponseEntity<Wallet> pay(@PathVariable Long userId,
                                      @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                      @RequestHeader(value = "X-User-Role", required = false) String role,
                                      @Valid @RequestBody PayRequest body) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(walletService.payMoney(userId, body.getAmount(), body.getOrderId()));
    }

    @GetMapping("/{userId}/statements")
    public ResponseEntity<List<Statement>> getStatements(@PathVariable Long userId,
                                                         @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                         @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(walletService.getStatements(userId));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Wallet>> getAllWallets(@RequestHeader(value = "X-User-Role", required = false) String role) {
        assertAdmin(role);
        return ResponseEntity.ok(walletService.getAllWallets());
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Map<String, String>> deleteWallet(@PathVariable Long userId,
                                                            @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertAdmin(role);
        walletService.deleteWallet(userId);
        return ResponseEntity.ok(Map.of("message", "Wallet deleted"));
    }

    private void assertOwnerOrAdmin(Long userId, String requesterId, String role) {
        if ("ADMIN".equals(role)) return;
        if (requesterId == null || !requesterId.equals(String.valueOf(userId))) {
            throw new RuntimeException("Forbidden: requested user does not match authenticated user.");
        }
    }

    private void assertAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Forbidden: admin role is required.");
        }
    }

}
