package com.booknest.review.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Review Entity - A customer's rating and comment on a book.
 * Only verified purchasers (users who actually bought the book) can review.
 */
@Entity
@Table(name = "reviews",
       uniqueConstraints = @UniqueConstraint(columnNames = {"bookId", "userId"}))
// uniqueConstraints ensures one user can only review a book once
@Data @NoArgsConstructor @AllArgsConstructor
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reviewId;

    /** Which book is being reviewed (ID from book-service) */
    @Column(nullable = false)
    private Long bookId;

    /** Which user wrote the review (ID from auth-service) */
    @Column(nullable = false)
    private Long userId;

    /** Reviewer's name (snapshot at review time) */
    private String userName;

    /**
     * Star rating: 1 to 5
     * @Column check would be DB-level, so we validate in service
     */
    @Column(nullable = false)
    private Integer rating;

    /** Written review text */
    @Column(columnDefinition = "TEXT")
    private String comment;

    /** When the review was written */
    @Column(nullable = false)
    private LocalDateTime reviewDate;

    /**
     * Only verified buyers can review.
     * Set to true by the service after checking order history.
     */
    @Column(nullable = false)
    private boolean verified = false;

    @Column(nullable = false)
    private boolean approved = false;

    @PrePersist
    protected void onCreate() { reviewDate = LocalDateTime.now(); }

    @PreUpdate
    protected void onUpdate() { reviewDate = LocalDateTime.now(); }
}
