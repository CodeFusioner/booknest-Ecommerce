package com.booknest.book.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * =====================================================
 * Book Entity - Represents a book in the catalog
 * =====================================================
 * 
 * Maps to the 'books' table in the booknest_books database.
 * Contains all information about a book including its inventory stock.
 */
@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Book {

    /**
     * Auto-generated primary key
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookId;

    /**
     * Title of the book - required
     */
    @NotBlank(message = "Book title is required")
    @Column(nullable = false)
    private String title;

    /**
     * Author of the book - required
     */
    @NotBlank(message = "Author name is required")
    @Column(nullable = false)
    private String author;

    /**
     * ISBN - International Standard Book Number (unique identifier for books)
     * unique = true ensures no two books have the same ISBN
     */
    @Column(unique = true)
    private String isbn;

    /**
     * Genre/category (e.g., "Fiction", "Science", "History")
     */
    @Column(nullable = false)
    private String genre;

    /**
     * Publisher name
     */
    private String publisher;

    /**
     * Price of the book - must be positive
     */
    @Positive(message = "Price must be greater than 0")
    @Column(nullable = false)
    private Double price;

    /**
     * Number of copies in stock
     * min = 0 prevents negative stock values
     */
    @Min(value = 0, message = "Stock cannot be negative")
    @Column(nullable = false)
    private Integer stock = 0;

    /**
     * Average rating (1.0 to 5.0) - updated when reviews are added
     */
    private Double rating = 0.0;

    /**
     * Total number of reviews - kept for quick display
     */
    private Integer reviewCount = 0;

    /**
     * Detailed description of the book
     */
    @Column(columnDefinition = "TEXT") // TEXT allows longer strings than VARCHAR
    private String description;

    /**
     * URL of the book cover image
     */
    private String coverImageUrl;

    /**
     * Publication date
     */
    private LocalDate publishedDate;

    /**
     * Whether this book is featured on the homepage
     */
    @Column(nullable = false)
    private boolean featured = false;

    /**
     * Number of pages
     */
    private Integer pages;

    /**
     * Language of the book
     */
    private String language = "English";

    /**
     * When this book listing was added to the platform
     */
    @Column(updatable = false)
    private LocalDateTime addedAt;

    /**
     * When this book listing was last updated
     */
    private LocalDateTime updatedAt;

    /**
     * Set timestamps automatically before persisting
     */
    @PrePersist
    protected void onCreate() {
        addedAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Update the updatedAt timestamp every time the entity is updated
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
