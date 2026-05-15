package com.booknest.order.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * OrderItem - A single book line item within an Order.
 *
 * Uses @Getter/@Setter instead of @Data to avoid infinite recursion
 * in toString()/hashCode() caused by the bidirectional @ManyToOne → @OneToMany link.
 */
@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemId;

    /** Book ID snapshot (from book-service) */
    @Column(nullable = false)
    private Long bookId;

    /** Book title snapshot at time of purchase */
    @Column(nullable = false)
    private String bookTitle;

    /** Author name snapshot */
    private String author;

    /** Cover image URL snapshot */
    private String coverImageUrl;

    /** Price at time of purchase — not affected by later price changes */
    @Column(nullable = false)
    private Double price;

    /** Number of copies ordered */
    @Column(nullable = false)
    private Integer quantity;

    /**
     * Back-reference to the parent Order.
     * @JsonIgnore: prevents Jackson from serializing this field (avoids infinite loop).
     * LAZY fetch prevents loading the entire Order when we only need item data.
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Override
    public String toString() {
        return "OrderItem{itemId=" + itemId + ", bookId=" + bookId +
               ", title=" + bookTitle + ", qty=" + quantity + "}";
    }
}
