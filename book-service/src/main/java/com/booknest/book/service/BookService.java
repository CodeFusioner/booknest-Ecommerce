package com.booknest.book.service;

import com.booknest.book.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Map;

/**
 * =====================================================
 * BookService Interface - Contract for Book Operations
 * =====================================================
 */
public interface BookService {
    Book addBook(Book book);
    List<Book> getAllBooks();
    Page<Book> getBooksPage(Pageable pageable);
    Book getBookById(Long bookId);
    List<Book> searchBooks(String keyword);
    Page<Book> discoverBooks(String q, String genre, String language, String author,
                             Double minPrice, Double maxPrice, Double minRating,
                             Boolean inStock, Pageable pageable);
    List<String> autocomplete(String q);
    List<Book> getRecommendations(String genre, String author, Long userId);
    List<Book> getByGenre(String genre);
    List<Book> getByAuthor(String author);
    Book updateBook(Long bookId, Book book);
    void deleteBook(Long bookId);
    Book updateStock(Long bookId, Integer quantity);
    List<Book> getFeaturedBooks();
    List<Book> getNewArrivals();
    List<Book> getTopRated();
    List<String> getAllGenres();
    void updateBookRating(Long bookId, Double newRating, Integer reviewCount);
    Map<String, Long> getGenreAnalytics();
    Map<String, Object> getInventoryAnalytics(Integer lowStockThreshold);
}
