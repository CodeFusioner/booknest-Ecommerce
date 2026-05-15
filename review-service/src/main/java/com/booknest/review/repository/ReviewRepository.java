package com.booknest.review.repository;

import com.booknest.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByBookIdAndApprovedTrueOrderByReviewDateDesc(Long bookId);

    List<Review> findByUserId(Long userId);

    Page<Review> findByUserId(Long userId, Pageable pageable);

    Optional<Review> findByBookIdAndUserId(Long bookId, Long userId);

    /** Average rating for a book — COALESCE returns 0.0 if no reviews exist */
    @Query("SELECT COALESCE(AVG(r.rating), 0.0) FROM Review r WHERE r.bookId = :bookId AND r.approved = true")
    Double avgRatingByBookId(@Param("bookId") Long bookId);

    /** Total review count for a book */
    int countByBookIdAndApprovedTrue(Long bookId);

    /**
     * Delete a review by its ID.
     * Using @Query with @Modifying is more explicit than a derived delete method.
     * @Transactional is required for any write operation in a repository.
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM Review r WHERE r.reviewId = :reviewId")
    void deleteByReviewId(@Param("reviewId") Long reviewId);

    /** Find by book for filtering */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.bookId = :bookId AND r.rating >= :minRating")
    Long countByBookIdAndMinRating(@Param("bookId") Long bookId, @Param("minRating") int minRating);
}
