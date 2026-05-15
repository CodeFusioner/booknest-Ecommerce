package com.booknest.review.resource;

import com.booknest.review.entity.Review;
import com.booknest.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * ReviewResource - REST API for Reviews
 *
 * POST   /api/reviews                  → Add review
 * GET    /api/reviews/book/{bookId}    → Reviews for a book
 * GET    /api/reviews/user/{userId}    → Reviews by a user
 * GET    /api/reviews/all              → All reviews (Admin)
 * GET    /api/reviews/book/{bookId}/avg → Average rating
 * PUT    /api/reviews/{reviewId}       → Update review
 * DELETE /api/reviews/{reviewId}       → Delete review
 */
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewResource {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<Review> addReview(@RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                            @RequestHeader(value = "X-User-Role", required = false) String role,
                                            @RequestBody Review review) {
        assertOwnerOrAdmin(review.getUserId(), requesterId, role);
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.addReview(review));
    }

    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<Review>> getByBook(@PathVariable Long bookId) {
        return ResponseEntity.ok(reviewService.getByBook(bookId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Review>> getByUser(@PathVariable Long userId,
                                                  @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                  @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(reviewService.getByUser(userId));
    }

    @GetMapping("/user/{userId}/page")
    public ResponseEntity<Page<Review>> getByUserPage(@PathVariable Long userId,
                                                      @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                      @RequestHeader(value = "X-User-Role", required = false) String role,
                                                      Pageable pageable) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(reviewService.getByUser(userId, pageable));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Review>> getAllReviews(@RequestHeader(value = "X-User-Role", required = false) String role) {
        assertAdmin(role);
        return ResponseEntity.ok(reviewService.getAllReviews());
    }

    @GetMapping("/all/page")
    public ResponseEntity<Page<Review>> getAllReviewsPage(@RequestHeader(value = "X-User-Role", required = false) String role,
                                                          Pageable pageable) {
        assertAdmin(role);
        return ResponseEntity.ok(reviewService.getAllReviews(pageable));
    }

    @GetMapping("/book/{bookId}/avg")
    public ResponseEntity<Map<String, Object>> getAvgRating(@PathVariable Long bookId) {
        return ResponseEntity.ok(Map.of(
            "bookId", bookId,
            "averageRating", reviewService.getAvgRating(bookId)
        ));
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<Review> updateReview(@PathVariable Long reviewId,
                                               @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                               @RequestHeader(value = "X-User-Role", required = false) String role,
                                               @RequestBody Map<String, Object> body) {
        Review existing = reviewService.getReview(reviewId);
        assertOwnerOrAdmin(existing.getUserId(), requesterId, role);
        Integer rating  = body.get("rating") != null ? ((Number) body.get("rating")).intValue() : null;
        String comment  = (String) body.get("comment");
        return ResponseEntity.ok(reviewService.updateReview(reviewId, rating, comment));
    }

    @PutMapping("/{reviewId}/approve")
    public ResponseEntity<Review> approveReview(@PathVariable Long reviewId,
                                                @RequestHeader(value = "X-User-Role", required = false) String role,
                                                @RequestParam(defaultValue = "true") boolean approved) {
        assertAdmin(role);
        return ResponseEntity.ok(reviewService.approveReview(reviewId, approved));
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Map<String, String>> deleteReview(@PathVariable Long reviewId,
                                                            @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                            @RequestHeader(value = "X-User-Role", required = false) String role) {
        Review existing = reviewService.getReview(reviewId);
        assertOwnerOrAdmin(existing.getUserId(), requesterId, role);
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok(Map.of("message", "Review deleted successfully"));
    }

    private void assertOwnerOrAdmin(Long userId, String requesterId, String role) {
        if ("ADMIN".equals(role)) return;
        if (requesterId == null || !requesterId.equals(String.valueOf(userId))) {
            throw new RuntimeException("Forbidden: requested user does not match authenticated user.");
        }
    }

    private void assertAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Forbidden: admin role is required.");
        }
    }

}
