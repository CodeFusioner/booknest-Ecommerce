package com.booknest.wishlist.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * WishlistItem - A single book saved in a Wishlist.
 * Uses @Getter/@Setter to avoid toString() infinite recursion.
 */
@Entity
@Table(name = "wishlist_items")
@Getter
@Setter
@NoArgsConstructor
public class WishlistItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemId;

    @Column(nullable = false)
    private Long bookId;

    private String bookTitle;
    private String author;
    private String coverImageUrl;
    private Double bookPrice;

    /**
     * @JsonIgnore: prevents Jackson from serializing back to Wishlist (stops infinite loop).
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wishlist_id", nullable = false)
    private Wishlist wishlist;

    @Override
    public String toString() {
        return "WishlistItem{itemId=" + itemId + ", bookId=" + bookId +
               ", title=" + bookTitle + "}";
    }
}
