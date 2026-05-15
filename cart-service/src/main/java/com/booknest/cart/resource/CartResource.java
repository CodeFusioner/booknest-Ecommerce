package com.booknest.cart.resource;

import com.booknest.cart.entity.Cart;
import com.booknest.cart.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * =====================================================
 * CartResource - REST API for Cart operations
 * =====================================================
 *
 * GET    /api/cart/{userId}                  → Get user's cart
 * POST   /api/cart/{userId}/items            → Add item to cart
 * DELETE /api/cart/{userId}/items/{itemId}   → Remove item
 * PATCH  /api/cart/{userId}/items/{itemId}   → Update quantity
 * DELETE /api/cart/{userId}/clear            → Clear entire cart
 * GET    /api/cart/{userId}/total            → Get cart total
 * GET    /api/cart/all                       → All carts (Admin)
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartResource {

    private final CartService cartService;

    @GetMapping("/{userId}")
    public ResponseEntity<Cart> getCart(@PathVariable Long userId,
                                        @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                        @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(cartService.getCartByUser(userId));
    }

    /**
     * POST /api/cart/{userId}/items
     * Body:
     * {
     *   "bookId": 1,
     *   "bookTitle": "Harry Potter",
     *   "price": 299.99,
     *   "coverImageUrl": "https://...",
     *   "author": "J.K. Rowling",
     *   "quantity": 1
     * }
     */
    @PostMapping("/{userId}/items")
    public ResponseEntity<Cart> addItem(@PathVariable Long userId,
                                        @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                        @RequestHeader(value = "X-User-Role", required = false) String role,
                                        @RequestBody Map<String, Object> body) {
        assertOwnerOrAdmin(userId, requesterId, role);
        Long bookId      = ((Number) body.get("bookId")).longValue();
        String bookTitle = (String) body.get("bookTitle");
        Double price     = ((Number) body.get("price")).doubleValue();
        String coverUrl  = (String) body.getOrDefault("coverImageUrl", "");
        String author    = (String) body.getOrDefault("author", "");
        Integer qty      = ((Number) body.getOrDefault("quantity", 1)).intValue();

        return ResponseEntity.ok(cartService.addItem(userId, bookId, bookTitle, price, coverUrl, author, qty));
    }

    @DeleteMapping("/{userId}/items/{itemId}")
    public ResponseEntity<Cart> removeItem(@PathVariable Long userId,
                                           @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                           @RequestHeader(value = "X-User-Role", required = false) String role,
                                           @PathVariable Long itemId) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(cartService.removeItem(userId, itemId));
    }

    @PatchMapping("/{userId}/items/{itemId}")
    public ResponseEntity<Cart> updateQuantity(@PathVariable Long userId,
                                               @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                               @RequestHeader(value = "X-User-Role", required = false) String role,
                                               @PathVariable Long itemId,
                                               @RequestBody Map<String, Integer> body) {
        assertOwnerOrAdmin(userId, requesterId, role);
        Integer qty = body.get("quantity");
        return ResponseEntity.ok(cartService.updateQuantity(userId, itemId, qty));
    }

    @DeleteMapping("/{userId}/clear")
    public ResponseEntity<Map<String, String>> clearCart(@PathVariable Long userId,
                                                         @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                         @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        cartService.clearCart(userId);
        return ResponseEntity.ok(Map.of("message", "Cart cleared successfully"));
    }

    @GetMapping("/{userId}/total")
    public ResponseEntity<Map<String, Double>> getTotal(@PathVariable Long userId,
                                                        @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                        @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(Map.of("total", cartService.cartTotal(userId)));
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllCarts(@RequestHeader(value = "X-User-Role", required = false) String role) {
        assertAdmin(role);
        return ResponseEntity.ok(cartService.getAllCarts());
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
