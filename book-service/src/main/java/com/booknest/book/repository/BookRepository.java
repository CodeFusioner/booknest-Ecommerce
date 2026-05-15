package com.booknest.book.repository;

import com.booknest.book.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * =====================================================
 * BookRepository - Database access for Books
 * =====================================================
 * 
 * Extends JpaRepository<Book, Long> which provides:
 * - save(book)      → INSERT or UPDATE
 * - findById(id)    → SELECT WHERE id = ?
 * - findAll()       → SELECT ALL
 * - deleteById(id)  → DELETE WHERE id = ?
 * - count()         → COUNT(*)
 * 
 * We add custom query methods below for searching/filtering.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Find books by title (case-insensitive partial match).
     */
    List<Book> findByTitleContainingIgnoreCase(String title);

    /**
     * Find books by author (case-insensitive partial match)
     */
    List<Book> findByAuthorContainingIgnoreCase(String author);

    /**
     * Find books by genre (exact match, case-insensitive)
     */
    List<Book> findByGenreIgnoreCase(String genre);

    /**
     * Find a book by its exact ISBN
     */
    Optional<Book> findByIsbn(String isbn);

    /**
     * Find books within a price range
     * Between: SELECT * FROM books WHERE price BETWEEN minPrice AND maxPrice
     */
    List<Book> findByPriceBetween(Double minPrice, Double maxPrice);

    /**
     * Find books with stock greater than a threshold
     * Used to filter out out-of-stock books
     */
    List<Book> findByStockGreaterThan(Integer stock);

    /**
     * Find featured books (for homepage display)
     */
    List<Book> findByFeaturedTrue();

    /**
     * Custom JPQL (Java Persistence Query Language) search.
     * 
     * JPQL is similar to SQL but uses entity names and field names,
     * not table/column names.
     * 
     * This searches across title, author, isbn, genre, and publisher
     * with a single keyword - like a "search everything" feature.
     * 
     * @Query - custom query annotation
     * @Param("keyword") - binds the method parameter to the JPQL :keyword
     */
    @Query("SELECT b FROM Book b WHERE " +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.isbn) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.genre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.publisher) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Book> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT b FROM Book b WHERE " +
           "(:q IS NULL OR :q = '' OR LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(b.author) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :q, '%'))) AND " +
           "(:genre IS NULL OR :genre = '' OR LOWER(b.genre) = LOWER(:genre)) AND " +
           "(:language IS NULL OR :language = '' OR LOWER(b.language) = LOWER(:language)) AND " +
           "(:author IS NULL OR :author = '' OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))) AND " +
           "(:minPrice IS NULL OR b.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR b.price <= :maxPrice) AND " +
           "(:minRating IS NULL OR b.rating >= :minRating) AND " +
           "(:inStock IS NULL OR :inStock = false OR b.stock > 0)")
    Page<Book> discover(@Param("q") String q,
                        @Param("genre") String genre,
                        @Param("language") String language,
                        @Param("author") String author,
                        @Param("minPrice") Double minPrice,
                        @Param("maxPrice") Double maxPrice,
                        @Param("minRating") Double minRating,
                        @Param("inStock") Boolean inStock,
                        Pageable pageable);

    /**
     * Get all distinct genres in the catalog.
     * Used to populate genre filter dropdown.
     * 
     * DISTINCT ensures no duplicate genre names.
     */
    @Query("SELECT DISTINCT b.genre FROM Book b ORDER BY b.genre")
    List<String> findAllGenres();

    /**
     * Get top N books by rating (for "Top Rated" section).
     * 
     * OrderByRatingDesc: ORDER BY rating DESC
     * We limit results in the service layer.
     */
    List<Book> findTop10ByOrderByRatingDesc();

    /**
     * Get most recently added books (for "New Arrivals" section).
     */
    List<Book> findTop10ByOrderByAddedAtDesc();

    /**
     * Count total books by genre (for admin analytics)
     */
    @Query("SELECT b.genre, COUNT(b) FROM Book b GROUP BY b.genre")
    List<Object[]> countByGenre();

    @Query("SELECT b FROM Book b WHERE b.stock <= :threshold ORDER BY b.stock ASC")
    List<Book> findLowStock(@Param("threshold") Integer threshold);
}
