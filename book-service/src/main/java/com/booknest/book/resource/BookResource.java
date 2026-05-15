package com.booknest.book.resource;

import com.booknest.book.entity.Book;
import com.booknest.book.service.BookService;
import com.booknest.book.service.MediaStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

/**
 * =====================================================
 * BookResource - REST API Controller for Books
 * =====================================================
 *
 * Exposes HTTP endpoints for book catalog operations.
 *
 * Endpoints:
 * GET    /api/books              → Get all books
 * GET    /api/books/{id}         → Get single book
 * GET    /api/books/search?q=    → Search books by keyword
 * GET    /api/books/genre/{g}    → Filter by genre
 * GET    /api/books/author/{a}   → Filter by author
 * GET    /api/books/featured     → Get featured books
 * GET    /api/books/new-arrivals → Get newest books
 * GET    /api/books/top-rated    → Get highest rated books
 * GET    /api/books/genres       → Get all genres
 * POST   /api/books              → Add a book (Admin)
 * PUT    /api/books/{id}         → Update a book (Admin)
 * DELETE /api/books/{id}         → Delete a book (Admin)
 * PATCH  /api/books/{id}/stock   → Update stock (Admin)
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookResource {

    private final BookService bookService;
    private final MediaStorageService mediaStorageService;

    // ── READ OPERATIONS (available to everyone) ──────────────────────────

    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    @GetMapping("/paged")
    public ResponseEntity<Page<Book>> getBooksPage(Pageable pageable) {
        return ResponseEntity.ok(bookService.getBooksPage(pageable));
    }

    @GetMapping("/discover")
    public ResponseEntity<Page<Book>> discoverBooks(@RequestParam(required = false) String q,
                                                    @RequestParam(required = false) String genre,
                                                    @RequestParam(required = false) String language,
                                                    @RequestParam(required = false) String author,
                                                    @RequestParam(required = false) Double minPrice,
                                                    @RequestParam(required = false) Double maxPrice,
                                                    @RequestParam(required = false) Double minRating,
                                                    @RequestParam(required = false) Boolean inStock,
                                                    Pageable pageable) {
        return ResponseEntity.ok(bookService.discoverBooks(q, genre, language, author, minPrice, maxPrice, minRating, inStock, pageable));
    }

    @GetMapping("/autocomplete")
    public ResponseEntity<List<String>> autocomplete(@RequestParam("q") String q) {
        return ResponseEntity.ok(bookService.autocomplete(q));
    }

    @GetMapping("/recommendations")
    public ResponseEntity<List<Book>> recommendations(@RequestParam(required = false) String genre,
                                                      @RequestParam(required = false) String author,
                                                      @RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(bookService.getRecommendations(genre, author, userId));
    }

    @GetMapping("/{bookId}")
    public ResponseEntity<Book> getBookById(@PathVariable Long bookId) {
        return ResponseEntity.ok(bookService.getBookById(bookId));
    }

    /** Search: GET /api/books/search?q=harry+potter */
    @GetMapping("/search")
    public ResponseEntity<List<Book>> searchBooks(@RequestParam("q") String keyword) {
        return ResponseEntity.ok(bookService.searchBooks(keyword));
    }

    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<Book>> getByGenre(@PathVariable String genre) {
        return ResponseEntity.ok(bookService.getByGenre(genre));
    }

    @GetMapping("/author/{author}")
    public ResponseEntity<List<Book>> getByAuthor(@PathVariable String author) {
        return ResponseEntity.ok(bookService.getByAuthor(author));
    }

    @GetMapping("/featured")
    public ResponseEntity<List<Book>> getFeatured() {
        return ResponseEntity.ok(bookService.getFeaturedBooks());
    }

    @GetMapping("/new-arrivals")
    public ResponseEntity<List<Book>> getNewArrivals() {
        return ResponseEntity.ok(bookService.getNewArrivals());
    }

    @GetMapping("/top-rated")
    public ResponseEntity<List<Book>> getTopRated() {
        return ResponseEntity.ok(bookService.getTopRated());
    }

    @GetMapping("/genres")
    public ResponseEntity<List<String>> getAllGenres() {
        return ResponseEntity.ok(bookService.getAllGenres());
    }

    @GetMapping("/analytics/genres")
    public ResponseEntity<Map<String, Long>> getGenreAnalytics(@RequestHeader(value = "X-User-Role", required = false) String role) {
        assertAdmin(role);
        return ResponseEntity.ok(bookService.getGenreAnalytics());
    }

    @GetMapping("/analytics/inventory")
    public ResponseEntity<Map<String, Object>> getInventoryAnalytics(@RequestHeader(value = "X-User-Role", required = false) String role,
                                                                    @RequestParam(defaultValue = "5") Integer lowStockThreshold) {
        assertAdmin(role);
        return ResponseEntity.ok(bookService.getInventoryAnalytics(lowStockThreshold));
    }

    // ── WRITE OPERATIONS (Admin only) ─────────────────────────────────────

    @PostMapping
    public ResponseEntity<Book> addBook(@RequestHeader(value = "X-User-Role", required = false) String role,
                                        @Valid @RequestBody Book book) {
        assertAdmin(role);
        Book savedBook = bookService.addBook(book);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBook);
    }

    @PostMapping("/upload-cover")
    public ResponseEntity<Map<String, String>> uploadCover(@RequestHeader(value = "X-User-Role", required = false) String role,
                                                           @RequestParam("file") MultipartFile file) {
        assertAdmin(role);
        String imageUrl = mediaStorageService.uploadBookCover(file);
        return ResponseEntity.ok(Map.of("imageUrl", imageUrl));
    }

    @PutMapping("/{bookId}")
    public ResponseEntity<Book> updateBook(@PathVariable Long bookId,
                                           @RequestHeader(value = "X-User-Role", required = false) String role,
                                           @RequestBody Book book) {
        assertAdmin(role);
        return ResponseEntity.ok(bookService.updateBook(bookId, book));
    }

    @DeleteMapping("/{bookId}")
    public ResponseEntity<Map<String, String>> deleteBook(@PathVariable Long bookId,
                                                          @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertAdmin(role);
        bookService.deleteBook(bookId);
        return ResponseEntity.ok(Map.of("message", "Book deleted successfully"));
    }

    /**
     * PATCH /api/books/{id}/stock
     * Body: { "quantity": 10 }   (positive = add stock, negative = reduce)
     */
    @PatchMapping("/{bookId}/stock")
    public ResponseEntity<Book> updateStock(@PathVariable Long bookId,
                                            @RequestHeader(value = "X-User-Role", required = false) String role,
                                            @RequestBody Map<String, Integer> body) {
        assertAdmin(role);
        Integer quantity = body.get("quantity");
        if (quantity == null) {
            throw new RuntimeException("'quantity' field is required");
        }
        return ResponseEntity.ok(bookService.updateStock(bookId, quantity));
    }

    /**
     * Internal endpoint: update rating after a new review
     * Called by review-service via RestTemplate
     */
    @PatchMapping("/{bookId}/rating")
    public ResponseEntity<Void> updateRating(@PathVariable Long bookId,
                                             @RequestBody Map<String, Object> body) {
        Double rating = ((Number) body.get("rating")).doubleValue();
        Integer count = ((Number) body.get("reviewCount")).intValue();
        bookService.updateBookRating(bookId, rating, count);
        return ResponseEntity.ok().build();
    }

    private void assertAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Forbidden: admin role is required.");
        }
    }
}
