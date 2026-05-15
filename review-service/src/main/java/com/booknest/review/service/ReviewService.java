package com.booknest.review.service;

import com.booknest.review.entity.Review;
import com.booknest.review.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;

/**
 * =====================================================
 * ReviewService - Business logic for Book Reviews
 * =====================================================
 *
 * After saving/deleting a review, this service calls the
 * book-service via HTTP to update the book's average rating.
 * This is inter-service communication using RestTemplate.
 *
 * The book-service URL is read from environment variable
 * BOOK_SERVICE_URL so it works both locally and in Docker:
 *   Local:  http://localhost:8082
 *   Docker: http://book-service:8082
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ReviewService {

    private static final Logger log = LoggerFactory.getLogger(ReviewService.class);

    private final ReviewRepository reviewRepository;

    // RestTemplate makes HTTP calls to other microservices
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Book service URL — reads from environment variable BOOK_SERVICE_URL.
     * Default: http://localhost:8082 (for local development).
     * In Docker (docker-compose), set BOOK_SERVICE_URL=http://book-service:8082.
     *
     * @Value injects from application.properties OR environment variables.
     */
    @org.springframework.beans.factory.annotation.Value(
        "${book.service.url:http://localhost:8082}"
    )
    private String bookServiceUrl;

    @Value("${order.service.url:http://localhost:8084}")
    private String orderServiceUrl;

    /**
     * Add a new review for a book.
     *
     * Business rules:
     * 1. A user can only review a book once
     * 2. Rating must be 1-5
     * 3. After saving, update book's average rating
     */
    public Review addReview(Review review) {
        // Rule 1: Check for duplicate review
        reviewRepository.findByBookIdAndUserId(review.getBookId(), review.getUserId())
                .ifPresent(r -> {
                    throw new RuntimeException("You have already reviewed this book. Use edit instead.");
                });

        // Rule 2: Validate rating range
        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new RuntimeException("Rating must be between 1 and 5 stars.");
        }

        if (!hasPurchasedBook(review.getUserId(), review.getBookId())) {
            throw new RuntimeException("Only verified purchasers can review this book.");
        }
        review.setVerified(true);
        review.setApproved(false);

        // Save review
        Review saved = reviewRepository.save(review);

        // Rule 3: Update book's average rating via HTTP call to book-service
        updateBookRating(review.getBookId());

        return saved;
    }

    /** Get all reviews for a specific book */
    @Transactional(readOnly = true)
    public List<Review> getByBook(Long bookId) {
        return reviewRepository.findByBookIdAndApprovedTrueOrderByReviewDateDesc(bookId);
    }

    /** Get all reviews written by a specific user */
    @Transactional(readOnly = true)
    public List<Review> getByUser(Long userId) {
        return reviewRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Page<Review> getByUser(Long userId, Pageable pageable) {
        return reviewRepository.findByUserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Review> getAllReviews(Pageable pageable) {
        return reviewRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Review getReview(Long reviewId) {
        return reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found: " + reviewId));
    }

    /** Update an existing review */
    public Review updateReview(Long reviewId, Integer newRating, String newComment) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found: " + reviewId));

        if (newRating != null) {
            if (newRating < 1 || newRating > 5) throw new RuntimeException("Rating must be 1-5.");
            review.setRating(newRating);
        }
        if (newComment != null) review.setComment(newComment);

        Review updated = reviewRepository.save(review);

        // Recalculate book rating
        updateBookRating(review.getBookId());

        return updated;
    }

    /** Delete a review */
    public void deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found: " + reviewId));
        Long bookId = review.getBookId();
        // Use the @Modifying JPQL query method
        reviewRepository.deleteByReviewId(reviewId);
        // Recalculate book rating after deletion
        updateBookRating(bookId);
    }

    /** Get average rating for a book */
    @Transactional(readOnly = true)
    public Double getAvgRating(Long bookId) {
        return reviewRepository.avgRatingByBookId(bookId);
    }

    /** Get all reviews (Admin) */
    @Transactional(readOnly = true)
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public Review approveReview(Long reviewId, boolean approved) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found: " + reviewId));
        review.setApproved(approved);
        Review updated = reviewRepository.save(review);
        updateBookRating(review.getBookId());
        return updated;
    }

    /**
     * Notify book-service to update the book's average rating.
     * Uses injected bookServiceUrl (works both locally and in Docker).
     */
    private void updateBookRating(Long bookId) {
        try {
            Double avgRating = reviewRepository.avgRatingByBookId(bookId);
            int reviewCount  = reviewRepository.countByBookIdAndApprovedTrue(bookId);

            Map<String, Object> body = Map.of(
                "rating",      Math.round(avgRating * 10.0) / 10.0,
                "reviewCount", reviewCount
            );

            restTemplate.patchForObject(
                bookServiceUrl + "/api/books/" + bookId + "/rating",
                body,
                Void.class
            );
        } catch (Exception e) {
            log.warn("Could not update book rating for book {}: {}", bookId, e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private boolean hasPurchasedBook(Long userId, Long bookId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.add("X-User-Id", String.valueOf(userId));
            headers.add("X-User-Role", "CUSTOMER");
            ResponseEntity<List> response = restTemplate.exchange(
                    orderServiceUrl + "/api/orders/user/" + userId,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    List.class
            );
            List<Map<String, Object>> orders = response.getBody();
            if (orders == null) return false;
            return orders.stream().anyMatch(order -> {
                String status = String.valueOf(order.get("orderStatus"));
                if (!List.of("CONFIRMED", "DISPATCHED", "DELIVERED").contains(status)) return false;
                Object itemsObj = order.get("items");
                if (!(itemsObj instanceof List<?> items)) return false;
                return items.stream().anyMatch(itemObj -> {
                    if (!(itemObj instanceof Map<?, ?> item)) return false;
                    Object id = item.get("bookId");
                    return id instanceof Number && ((Number) id).longValue() == bookId;
                });
            });
        } catch (Exception ex) {
            log.warn("Could not verify purchase for user {} book {}: {}", userId, bookId, ex.getMessage());
            return false;
        }
    }
}
