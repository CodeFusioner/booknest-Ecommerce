package com.booknest.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Notification Entity - An in-app or email alert for a user.
 *
 * type examples:
 *   "ORDER_PLACED", "ORDER_CONFIRMED", "ORDER_DISPATCHED",
 *   "ORDER_DELIVERED", "ORDER_CANCELLED",
 *   "PAYMENT_SUCCESS", "PAYMENT_FAILURE", "LOW_STOCK"
 */
@Entity
@Table(name = "notifications")
@Data @NoArgsConstructor @AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long notificationId;

    /** Who should receive this notification */
    @Column(nullable = false)
    private Long userId;

    /** Category of notification (e.g. "ORDER_PLACED") */
    @Column(nullable = false)
    private String type;

    /** Human-readable message */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    /** Has the user seen/read this notification? */
    @Column(nullable = false)
    private boolean isRead = false;

    /** When this notification was created */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}
