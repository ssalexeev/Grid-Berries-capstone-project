package org.capstone.service;

import client.CatalogClient;
import client.CatalogProductResponse;
import org.capstone.domain.Cart;
import org.capstone.domain.CartItem;
import org.capstone.domain.User;
import org.capstone.repository.jpa.CartItemRepository;
import org.capstone.repository.jpa.CartRepository;
import org.capstone.util.exception.EntityConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {
    @Mock
    private CartRepository cartRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private UserService userService;
    @Mock
    private CatalogClient catalogClient;

    @InjectMocks
    private CartService cartService;

    @Test
    void addItemIncrementsExistingLineUsingCatalogPriceSnapshot() {
        CartItem existingItem = CartItem.builder()
                .id(8L)
                .productId(4L)
                .productTitle("Strawberries")
                .productPrice(new BigDecimal("3.50"))
                .quantity(2)
                .build();
        Cart cart = Cart.builder()
                .id(2L)
                .user(User.builder().id(1L).build())
                .cartItems(new ArrayList<>(List.of(existingItem)))
                .build();
        when(catalogClient.getProduct(4L)).thenReturn(product(10));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));

        Cart updated = cartService.addItem(1L, 4L, 3);

        assertEquals(5, updated.getCartItems().get(0).getQuantity());
        assertEquals(new BigDecimal("17.50"), updated.getTotalAmount());
    }

    @Test
    void addItemRejectsQuantityThatExceedsCatalogStock() {
        CartItem existingItem = CartItem.builder()
                .id(8L)
                .productId(4L)
                .productTitle("Strawberries")
                .productPrice(new BigDecimal("3.50"))
                .quantity(2)
                .build();
        Cart cart = Cart.builder()
                .id(2L)
                .cartItems(new ArrayList<>(List.of(existingItem)))
                .build();
        when(catalogClient.getProduct(4L)).thenReturn(product(4));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));

        assertThrows(EntityConstraintViolationException.class, () -> cartService.addItem(1L, 4L, 3));
    }

    private CatalogProductResponse product(int stock) {
        return new CatalogProductResponse(
                4L, "Strawberries", null, new BigDecimal("3.50"), stock, null,
                "ACTIVE", 7L, List.of(2L));
    }
}
