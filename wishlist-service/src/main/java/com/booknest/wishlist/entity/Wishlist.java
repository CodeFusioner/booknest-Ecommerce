package com.booknest.wishlist.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Wishlist - Saved list of books a customer wants to buy later.
 * Uses @Getter/@Setter (not @Data) to avoid toString() infinite recursion
 * via the bidirectional Wishlist ↔ WishlistItem relationship.
 */
@Entity
@Table(name = "wishlists")
@Getter
@Setter
@NoArgsConstructor
public class Wishlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long wishlistId;

    @Column(nullable = false, unique = true)
    private Long userId;

    private LocalDate createdAt = LocalDate.now();

    @OneToMany(mappedBy = "wishlist", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.EAGER)
    private List<WishlistItem> items = new ArrayList<>();

    @Override
    public String toString() {
        return "Wishlist{wishlistId=" + wishlistId + ", userId=" + userId +
               ", items=" + items.size() + "}";
    }
}
