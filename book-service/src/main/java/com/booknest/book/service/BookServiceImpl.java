package com.booknest.book.service;

import com.booknest.book.entity.Book;
import com.booknest.book.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

/**
 * =====================================================
 * BookServiceImpl - Business Logic for Book Catalog
 * =====================================================
 * 
 * Handles all business logic related to books:
 * - CRUD operations (Create, Read, Update, Delete)
 * - Search and filtering
 * - Stock management
 * - Analytics
 * 
 * @Transactional - ensures DB operations are atomic
 *   If multiple DB operations are in one method and one fails,
 *   all changes are rolled back (prevents partial updates)
 */
@Service
@RequiredArgsConstructor
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    /**
     * Add a new book to the catalog.
     * Validates that ISBN doesn't already exist.
     */
    @Override
    public Book addBook(Book book) {
        // If ISBN is provided, check it's not already in use
        if (book.getIsbn() != null && !book.getIsbn().isEmpty()) {
            bookRepository.findByIsbn(book.getIsbn()).ifPresent(existingBook -> {
                throw new RuntimeException("A book with ISBN " + book.getIsbn() + " already exists");
            });
        }
        return bookRepository.save(book);
    }

    /**
     * Get all books in the catalog.
     * 
     * @Transactional(readOnly = true) - optimization for read operations
     * Tells the DB this is read-only, allowing better performance
     */
    @Override
    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Book> getBooksPage(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    /**
     * Get a single book by its ID.
     * Throws an exception if not found (404 Not Found behavior).
     */
    @Override
    @Transactional(readOnly = true)
    public Book getBookById(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + bookId));
    }

    /**
     * Search books using a keyword.
     * Searches across title, author, ISBN, genre, and publisher.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return bookRepository.findAll(); // Return all books if no keyword
        }
        return bookRepository.searchByKeyword(keyword.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Book> discoverBooks(String q, String genre, String language, String author,
                                    Double minPrice, Double maxPrice, Double minRating,
                                    Boolean inStock, Pageable pageable) {
        return bookRepository.discover(q, genre, language, author, minPrice, maxPrice, minRating, inStock, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> autocomplete(String q) {
        if (q == null || q.isBlank()) return List.of();
        return bookRepository.searchByKeyword(q.trim()).stream()
                .flatMap(book -> java.util.stream.Stream.of(book.getTitle(), book.getAuthor(), book.getGenre()))
                .filter(Objects::nonNull)
                .distinct()
                .limit(10)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> getRecommendations(String genre, String author, Long userId) {
        Pageable top = PageRequest.of(0, 10);
        Page<Book> recommendations = bookRepository.discover(null, genre, null, author, null, null, 3.5, true, top);
        if (!recommendations.isEmpty()) return recommendations.getContent();
        return bookRepository.findTop10ByOrderByRatingDesc();
    }

    /**
     * Get books by genre.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Book> getByGenre(String genre) {
        return bookRepository.findByGenreIgnoreCase(genre);
    }

    /**
     * Get books by author.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Book> getByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }

    /**
     * Update an existing book's information.
     * Only updates fields that are provided (not null).
     */
    @Override
    public Book updateBook(Long bookId, Book updatedBook) {
        // Find the existing book
        Book existingBook = getBookById(bookId);

        // Update fields only if they are provided
        if (updatedBook.getTitle() != null) existingBook.setTitle(updatedBook.getTitle());
        if (updatedBook.getAuthor() != null) existingBook.setAuthor(updatedBook.getAuthor());
        if (updatedBook.getIsbn() != null) existingBook.setIsbn(updatedBook.getIsbn());
        if (updatedBook.getGenre() != null) existingBook.setGenre(updatedBook.getGenre());
        if (updatedBook.getPublisher() != null) existingBook.setPublisher(updatedBook.getPublisher());
        if (updatedBook.getPrice() != null) existingBook.setPrice(updatedBook.getPrice());
        if (updatedBook.getStock() != null) existingBook.setStock(updatedBook.getStock());
        if (updatedBook.getDescription() != null) existingBook.setDescription(updatedBook.getDescription());
        if (updatedBook.getCoverImageUrl() != null) existingBook.setCoverImageUrl(updatedBook.getCoverImageUrl());
        if (updatedBook.getPublishedDate() != null) existingBook.setPublishedDate(updatedBook.getPublishedDate());
        if (updatedBook.getPages() != null) existingBook.setPages(updatedBook.getPages());
        if (updatedBook.getLanguage() != null) existingBook.setLanguage(updatedBook.getLanguage());
        existingBook.setFeatured(updatedBook.isFeatured());

        return bookRepository.save(existingBook);
    }

    /**
     * Delete a book from the catalog.
     */
    @Override
    public void deleteBook(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new RuntimeException("Book not found with ID: " + bookId);
        }
        bookRepository.deleteById(bookId);
    }

    /**
     * Update stock level for a book.
     * Used by admin and when orders are placed/cancelled.
     * 
     * quantity can be:
     * - Positive: adding stock (admin restocking)
     * - Negative: reducing stock (order placed)
     * - Zero: setting stock to zero (mark as out of stock)
     */
    @Override
    public Book updateStock(Long bookId, Integer quantity) {
        Book book = getBookById(bookId);
        
        // New stock = current stock + quantity change
        int newStock = book.getStock() + quantity;
        
        // Prevent negative stock
        if (newStock < 0) {
            throw new RuntimeException("Insufficient stock. Available: " + book.getStock() + ", Requested: " + (-quantity));
        }
        
        book.setStock(newStock);
        return bookRepository.save(book);
    }

    /**
     * Get featured books for homepage display.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Book> getFeaturedBooks() {
        return bookRepository.findByFeaturedTrue();
    }

    /**
     * Get newly added books (sorted by date added, most recent first).
     */
    @Override
    @Transactional(readOnly = true)
    public List<Book> getNewArrivals() {
        return bookRepository.findTop10ByOrderByAddedAtDesc();
    }

    /**
     * Get top-rated books.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Book> getTopRated() {
        return bookRepository.findTop10ByOrderByRatingDesc();
    }

    /**
     * Get all available genres (for filter dropdown).
     */
    @Override
    @Transactional(readOnly = true)
    public List<String> getAllGenres() {
        return bookRepository.findAllGenres();
    }

    /**
     * Update a book's average rating.
     * Called by the Review Service when a new review is added.
     */
    @Override
    public void updateBookRating(Long bookId, Double newRating, Integer reviewCount) {
        Book book = getBookById(bookId);
        book.setRating(newRating);
        book.setReviewCount(reviewCount);
        bookRepository.save(book);
    }

    /**
     * Get analytics: book count per genre.
     * Used by admin dashboard.
     * 
     * Returns a Map like: {"Fiction": 45, "Science": 23, "History": 18}
     */
    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getGenreAnalytics() {
        // bookRepository.countByGenre() returns List<Object[]>
        // Each Object[] has: [0] = genre name (String), [1] = count (Long)
        return bookRepository.countByGenre()
                .stream()
                .collect(Collectors.toMap(
                    row -> (String) row[0],    // Key: genre name
                    row -> (Long) row[1]       // Value: count
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getInventoryAnalytics(Integer lowStockThreshold) {
        int threshold = lowStockThreshold == null ? 5 : lowStockThreshold;
        Map<String, Object> analytics = new HashMap<>();
        List<Book> lowStock = bookRepository.findLowStock(threshold);
        analytics.put("totalBooks", bookRepository.count());
        analytics.put("lowStockCount", lowStock.size());
        analytics.put("outOfStockCount", lowStock.stream().filter(book -> book.getStock() != null && book.getStock() == 0).count());
        analytics.put("lowStockBooks", lowStock);
        return analytics;
    }
}
