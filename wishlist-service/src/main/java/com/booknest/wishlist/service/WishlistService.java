package com.booknest.wishlist.service;

import com.booknest.wishlist.entity.Wishlist;
import com.booknest.wishlist.entity.WishlistItem;
import com.booknest.wishlist.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;

/**
 * WishlistService - Business logic for Wishlist management.
 *
 * Allows customers to:
 * - Save books for future purchase
 * - Remove books from wishlist
 * - Move items directly to cart (via HTTP call to cart-service)
 */
@Service
@RequiredArgsConstructor
@Transactional
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @org.springframework.beans.factory.annotation.Value("${cart.service.url:http://localhost:8083}")
    private String cartServiceUrl;

    /**
     * Get a user's wishlist. Creates one if it doesn't exist yet.
     */
    public Wishlist getWishlistByUser(Long userId) {
        return wishlistRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Wishlist w = new Wishlist();
                    w.setUserId(userId);
                    return wishlistRepository.save(w);
                });
    }

    /**
     * Add a book to the wishlist.
     * If the book is already in the wishlist, we skip (no duplicates).
     */
    public Wishlist addBook(Long userId, Long bookId, String bookTitle,
                            String author, String coverUrl, Double bookPrice) {
        Wishlist wishlist = getWishlistByUser(userId);

        // Check if book already exists in wishlist
        boolean alreadyExists = wishlist.getItems().stream()
                .anyMatch(item -> item.getBookId().equals(bookId));

        if (alreadyExists) {
            throw new RuntimeException("Book is already in your wishlist.");
        }

        WishlistItem item = new WishlistItem();
        item.setBookId(bookId);
        item.setBookTitle(bookTitle);
        item.setAuthor(author);
        item.setCoverImageUrl(coverUrl);
        item.setBookPrice(bookPrice);
        item.setWishlist(wishlist);
        wishlist.getItems().add(item);

        return wishlistRepository.save(wishlist);
    }

    /**
     * Remove a specific item from the wishlist.
     */
    public Wishlist removeBook(Long userId, Long itemId) {
        Wishlist wishlist = getWishlistByUser(userId);
        boolean removed = wishlist.getItems().removeIf(i -> i.getItemId().equals(itemId));
        if (!removed) throw new RuntimeException("Wishlist item not found: " + itemId);
        return wishlistRepository.save(wishlist);
    }

    /**
     * Clear all items from the wishlist.
     */
    public void clearWishlist(Long userId) {
        Wishlist wishlist = getWishlistByUser(userId);
        wishlist.getItems().clear();
        wishlistRepository.save(wishlist);
    }

    public Wishlist moveToCart(Long userId, Long itemId) {
        Wishlist wishlist = getWishlistByUser(userId);
        WishlistItem item = wishlist.getItems().stream()
                .filter(entry -> entry.getItemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Wishlist item not found: " + itemId));

        Map<String, Object> payload = Map.of(
                "bookId", item.getBookId(),
                "bookTitle", item.getBookTitle(),
                "author", item.getAuthor(),
                "coverImageUrl", item.getCoverImageUrl(),
                "price", item.getBookPrice(),
                "quantity", 1
        );

        HttpHeaders headers = new HttpHeaders();
        headers.add("X-User-Id", String.valueOf(userId));
        headers.add("X-User-Role", "CUSTOMER");

        restTemplate.postForObject(
                cartServiceUrl + "/api/cart/" + userId + "/items",
                new HttpEntity<>(payload, headers),
                Object.class
        );

        wishlist.getItems().removeIf(entry -> entry.getItemId().equals(itemId));
        return wishlistRepository.save(wishlist);
    }

    /**
     * Get all wishlists (Admin view).
     */
    @Transactional(readOnly = true)
    public List<Wishlist> getAllWishlists() {
        return wishlistRepository.findAll();
    }
}
