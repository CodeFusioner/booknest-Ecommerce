package com.booknest.cart.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * CartItem Entity - A single book entry inside a Cart.
 * Uses @Getter/@Setter to prevent toString() infinite recursion via Cart ↔ CartItem.
 */
@Entity
@Table(name = "cart_items")
@Getter
@Setter
@NoArgsConstructor
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemId;

    /** Book ID from book-service (no JPA join — different microservice DB) */
    @Column(nullable = false)
    private Long bookId;

    /** Snapshot of title so cart shows correct title even if book is later edited */
    @Column(nullable = false)
    private String bookTitle;

    /** Snapshot of cover image URL */
    private String coverImageUrl;

    /** Snapshot of author name */
    private String author;

    /** Price at the time the item was added to the cart */
    @Column(nullable = false)
    private Double price;

    /** Number of copies in the cart */
    @Column(nullable = false)
    private Integer quantity = 1;

    /**
     * Back-reference to the parent Cart.
     * @JsonIgnore: tells Jackson NOT to serialize this field.
     * Without it, Jackson would try Cart → items → CartItem → cart → items → ... (infinite loop)
     * LAZY fetch: don't load the full Cart when we only need CartItem data.
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    /** Convenience method: subtotal for this line item */
    public Double getSubtotal() {
        return price * quantity;
    }

    @Override
    public String toString() {
        return "CartItem{itemId=" + itemId + ", bookId=" + bookId +
               ", qty=" + quantity + ", price=" + price + "}";
    }
}
