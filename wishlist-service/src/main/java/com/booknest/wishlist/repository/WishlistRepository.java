package com.booknest.wishlist.repository;

import com.booknest.wishlist.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    Optional<Wishlist> findByUserId(Long userId);
    boolean existsByUserId(Long userId);

    /** @Modifying + @Transactional required for derived DELETE queries in Spring Data JPA */
    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}
