package com.booknest.cart.service;

import com.booknest.cart.entity.Cart;
import com.booknest.cart.entity.CartItem;
import com.booknest.cart.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * =====================================================
 * CartService - Business logic for Shopping Cart
 * =====================================================
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartRepository cartRepository;

    /**
     * Get the cart for a user.
     * If the user has no cart yet, create one automatically.
     * This is called "lazy initialization" - create on first access.
     */
    public Cart getCartByUser(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    // No cart found - create a fresh empty cart
                    Cart newCart = new Cart();
                    newCart.setUserId(userId);
                    newCart.setTotalPrice(0.0);
                    return cartRepository.save(newCart);
                });
    }

    /**
     * Add a book to the cart.
     *
     * Logic:
     * - If the book is already in the cart → increase quantity
     * - If the book is not in the cart → add a new CartItem
     *
     * @param userId       - who is adding the item
     * @param bookId       - which book to add
     * @param bookTitle    - book title (snapshot)
     * @param price        - price at time of adding
     * @param coverUrl     - cover image URL (snapshot)
     * @param author       - author (snapshot)
     * @param quantity     - how many copies to add
     */
    public Cart addItem(Long userId, Long bookId, String bookTitle,
                        Double price, String coverUrl, String author, Integer quantity) {

        Cart cart = getCartByUser(userId);

        // Check if this book is already in the cart
        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getBookId().equals(bookId))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            // Book already in cart → just increase quantity
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
        } else {
            // Book not in cart → add a new CartItem
            CartItem newItem = new CartItem();
            newItem.setBookId(bookId);
            newItem.setBookTitle(bookTitle);
            newItem.setPrice(price);
            newItem.setCoverImageUrl(coverUrl);
            newItem.setAuthor(author);
            newItem.setQuantity(quantity);
            newItem.setCart(cart); // Link this item to the cart
            cart.getItems().add(newItem);
        }

        // Recalculate total
        cart.recalculateTotal();
        return cartRepository.save(cart);
    }

    /**
     * Remove a specific CartItem from the cart.
     *
     * @param userId - owner of the cart
     * @param itemId - which cart item to remove
     */
    public Cart removeItem(Long userId, Long itemId) {
        Cart cart = getCartByUser(userId);

        // Remove the item with the matching itemId
        boolean removed = cart.getItems().removeIf(item -> item.getItemId().equals(itemId));

        if (!removed) {
            throw new RuntimeException("Cart item not found with ID: " + itemId);
        }

        cart.recalculateTotal();
        return cartRepository.save(cart);
    }

    /**
     * Update the quantity of a cart item.
     * If newQuantity is 0 or less, remove the item entirely.
     */
    public Cart updateQuantity(Long userId, Long itemId, Integer newQuantity) {
        if (newQuantity <= 0) {
            return removeItem(userId, itemId); // Treat quantity 0 as removal
        }

        Cart cart = getCartByUser(userId);

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getItemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cart item not found: " + itemId));

        item.setQuantity(newQuantity);
        cart.recalculateTotal();
        return cartRepository.save(cart);
    }

    /**
     * Clear all items from the cart (after order is placed).
     */
    public void clearCart(Long userId) {
        Cart cart = getCartByUser(userId);
        cart.getItems().clear(); // Remove all items
        cart.setTotalPrice(0.0);
        cartRepository.save(cart);
    }

    /**
     * Get all carts (Admin view).
     */
    @Transactional(readOnly = true)
    public List<Cart> getAllCarts() {
        return cartRepository.findAll();
    }

    /**
     * Calculate the cart total price.
     */
    @Transactional(readOnly = true)
    public Double cartTotal(Long userId) {
        Cart cart = getCartByUser(userId);
        return cart.getTotalPrice();
    }
}
