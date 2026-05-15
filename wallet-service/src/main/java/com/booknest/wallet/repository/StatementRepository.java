package com.booknest.wallet.repository;

import com.booknest.wallet.entity.Statement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StatementRepository extends JpaRepository<Statement, Long> {

    /** Get all statements for a specific wallet (sorted newest first) */
    List<Statement> findByWallet_WalletIdOrderByDateTimeDesc(Long walletId);

    /** Filter statements by type: "DEPOSIT" or "WITHDRAWAL" */
    List<Statement> findByWallet_WalletIdAndTransactionType(Long walletId, String type);

    /** Find statements related to a specific order */
    List<Statement> findByOrderId(Long orderId);
}
