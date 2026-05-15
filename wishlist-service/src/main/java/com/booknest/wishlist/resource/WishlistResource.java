package com.booknest.wishlist.resource;

import com.booknest.wishlist.entity.Wishlist;
import com.booknest.wishlist.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * WishlistResource - REST API for Wishlists
 *
 * GET    /api/wishlist/{userId}              → Get wishlist
 * POST   /api/wishlist/{userId}/items        → Add book
 * DELETE /api/wishlist/{userId}/items/{id}   → Remove book
 * DELETE /api/wishlist/{userId}/clear        → Clear wishlist
 * GET    /api/wishlist/all                   → All wishlists (Admin)
 */
@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistResource {

    private final WishlistService wishlistService;

    @GetMapping("/{userId}")
    public ResponseEntity<Wishlist> getWishlist(@PathVariable Long userId,
                                                @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(wishlistService.getWishlistByUser(userId));
    }

    /**
     * Body: {bookId, bookTitle, author, coverImageUrl, bookPrice}
     */
    @PostMapping("/{userId}/items")
    public ResponseEntity<Wishlist> addBook(@PathVariable Long userId,
                                            @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                            @RequestHeader(value = "X-User-Role", required = false) String role,
                                            @RequestBody Map<String, Object> body) {
        assertOwnerOrAdmin(userId, requesterId, role);
        Long bookId     = ((Number) body.get("bookId")).longValue();
        String title    = (String) body.get("bookTitle");
        String author   = (String) body.getOrDefault("author", "");
        String coverUrl = (String) body.getOrDefault("coverImageUrl", "");
        Double price    = ((Number) body.getOrDefault("bookPrice", 0)).doubleValue();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(wishlistService.addBook(userId, bookId, title, author, coverUrl, price));
    }

    @DeleteMapping("/{userId}/items/{itemId}")
    public ResponseEntity<Wishlist> removeBook(@PathVariable Long userId,
                                               @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                               @RequestHeader(value = "X-User-Role", required = false) String role,
                                               @PathVariable Long itemId) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(wishlistService.removeBook(userId, itemId));
    }

    @DeleteMapping("/{userId}/clear")
    public ResponseEntity<Map<String,String>> clearWishlist(@PathVariable Long userId,
                                                            @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                            @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        wishlistService.clearWishlist(userId);
        return ResponseEntity.ok(Map.of("message","Wishlist cleared"));
    }

    @PostMapping("/{userId}/items/{itemId}/move-to-cart")
    public ResponseEntity<Wishlist> moveToCart(@PathVariable Long userId,
                                               @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                               @RequestHeader(value = "X-User-Role", required = false) String role,
                                               @PathVariable Long itemId) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(wishlistService.moveToCart(userId, itemId));
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllWishlists(@RequestHeader(value = "X-User-Role", required = false) String role) {
        assertAdmin(role);
        return ResponseEntity.ok(wishlistService.getAllWishlists());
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
