package com.booknest.cart.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================
 * Cart Entity - Shopping cart for a customer
 * =====================================================
 *
 * Uses @Getter/@Setter (not @Data) to prevent Lombok from generating
 * toString()/hashCode() that traverse the @OneToMany "items" list,
 * which would cause StackOverflowError due to Cart ↔ CartItem cycle.
 */
@Entity
@Table(name = "carts")
@Getter
@Setter
@NoArgsConstructor
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartId;

    /**
     * Owner of this cart.
     * We store only the userId — not a @ManyToOne — because User is in
     * a different microservice with its own separate database.
     */
    @Column(nullable = false, unique = true)
    private Long userId;

    /** Computed total updated whenever items change */
    @Column(nullable = false)
    private Double totalPrice = 0.0;

    /**
     * cascade = ALL  → persist/delete items with the Cart
     * orphanRemoval  → remove CartItem from DB when removed from this list
     * fetch = EAGER  → load items immediately (cart page always needs them)
     */
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.EAGER)
    private List<CartItem> items = new ArrayList<>();

    /** Recalculate total price: sum of (price × quantity) for each item */
    public void recalculateTotal() {
        this.totalPrice = items.stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }

    @Override
    public String toString() {
        return "Cart{cartId=" + cartId + ", userId=" + userId +
               ", totalPrice=" + totalPrice + ", items=" + items.size() + "}";
    }
}
