package com.booknest.cart.service;

import com.booknest.cart.entity.Cart;
import com.booknest.cart.entity.CartItem;
import com.booknest.cart.repository.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private CartService cartService;

    @Test
    void addItemCreatesCartAndCalculatesTotal() {
        when(cartRepository.findByUserId(10L)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cart cart = cartService.addItem(10L, 1L, "Clean Code", 450.0, "", "Robert Martin", 2);

        assertEquals(10L, cart.getUserId());
        assertEquals(1, cart.getItems().size());
        assertEquals(900.0, cart.getTotalPrice());
        verify(cartRepository, times(2)).save(any(Cart.class));
    }

    @Test
    void updateQuantityRemovesItemWhenQuantityIsZero() {
        Cart cart = new Cart();
        cart.setUserId(10L);
        CartItem item = new CartItem();
        item.setItemId(99L);
        item.setBookId(1L);
        item.setBookTitle("Refactoring");
        item.setPrice(300.0);
        item.setQuantity(1);
        item.setCart(cart);
        cart.getItems().add(item);
        cart.recalculateTotal();

        when(cartRepository.findByUserId(10L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cart updated = cartService.updateQuantity(10L, 99L, 0);

        assertTrue(updated.getItems().isEmpty());
        assertEquals(0.0, updated.getTotalPrice());
    }
}
