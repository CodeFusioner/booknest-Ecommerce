package com.booknest.order.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================
 * Order Entity - Represents a placed order
 * =====================================================
 *
 * IMPORTANT: We use @Getter/@Setter instead of @Data here.
 * @Data generates toString() and hashCode() that traverse
 * the @OneToMany "items" list, which causes infinite recursion
 * because OrderItem has a back-reference to Order.
 *
 * Order lifecycle:
 *   PLACED → CONFIRMED → DISPATCHED → DELIVERED
 *   Any stage can transition to CANCELLED
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    /** Customer who placed the order (ID from auth-service) */
    @Column(nullable = false)
    private Long userId;

    /** Timestamp set automatically on first persist */
    @Column(nullable = false)
    private LocalDateTime orderDate;

    /** Total amount paid or to be paid */
    @Column(nullable = false)
    private Double amountPaid;

    /**
     * Payment method:
     * "COD"       = Cash on Delivery
     * "WALLET"    = Paid via e-wallet
     * "RAZORPAY"  = Paid via Razorpay card / UPI
     */
    @Column(nullable = false)
    private String modeOfPayment;

    /**
     * Current status — transitions managed by Admin:
     * PLACED → CONFIRMED → DISPATCHED → DELIVERED | CANCELLED
     */
    @Column(nullable = false)
    private String orderStatus = "PLACED";

    /** Razorpay payment ID returned after successful online payment */
    private String razorpayPaymentId;

    /** Razorpay order ID (if created server-side) */
    private String razorpayOrderId;

    /**
     * Delivery address embedded directly into the orders table.
     * This is a snapshot — changing a user's saved address won't affect past orders.
     */
    @Embedded
    private Address deliveryAddress;

    /**
     * Line items in this order.
     * CascadeType.ALL: persist/delete items when the order is persisted/deleted.
     * orphanRemoval: deleting an item from the list also deletes it from DB.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderItem> items = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        orderDate = LocalDateTime.now();
    }

    /** Recalculate amountPaid from the current list of items */
    public void recalculateAmount() {
        this.amountPaid = items.stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();
    }

    @Override
    public String toString() {
        return "Order{orderId=" + orderId + ", userId=" + userId +
               ", status=" + orderStatus + ", amount=" + amountPaid + "}";
    }
}
