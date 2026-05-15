package com.booknest.cart.repository;

import com.booknest.cart.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

/**
 * CartRepository - DB access for Cart entities.
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    /** Find the cart belonging to a specific user */
    Optional<Cart> findByUserId(Long userId);

    /** Check if a cart exists for a user (used to avoid creating duplicates) */
    boolean existsByUserId(Long userId);

    /**
     * Delete a cart by userId.
     * @Modifying + @Transactional required for any DELETE/UPDATE derived query in Spring Data JPA.
     */
    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}
