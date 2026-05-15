package com.booknest.wallet.repository;

import com.booknest.wallet.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

/**
 * WalletRepository - DB access for Wallet.
 */
@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    /** Find wallet by the user who owns it */
    Optional<Wallet> findByUserId(Long userId);

    /** Check if a wallet already exists for a user */
    boolean existsByUserId(Long userId);

    /**
     * Delete wallet when user is deleted.
     * @Modifying + @Transactional required for derived DELETE queries.
     */
    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}
