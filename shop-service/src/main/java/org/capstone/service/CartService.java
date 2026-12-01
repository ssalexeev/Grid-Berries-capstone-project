package org.capstone.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.capstone.domain.Cart;
import org.capstone.domain.CartItem;
import org.capstone.domain.User;
import org.capstone.repository.jpa.CartItemRepository;
import org.capstone.repository.jpa.CartRepository;
import client.CatalogClient;
import client.CatalogProductResponse;
import org.capstone.util.exception.EntityConstraintViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Validated
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserService userService;
    private final CatalogClient catalogClient;


    // todo  create a cart context and validate it through validators?
    @Transactional
    public Cart getCart(Long userId) {
        return getOrCreateCart(userId);
    }

    @Transactional
    public Cart addItem(@NotNull Long userId, @NotNull Long productId,@NotNull @Positive Integer requiredQuantity) {
        CatalogProductResponse product = catalogClient.getProduct(productId);
        if (!"ACTIVE".equals(product.status())) {
            throw new EntityConstraintViolationException("Product is not available");
        }

        Cart cart = getOrCreateCart(userId);
        CartItem existingItem = cart.getCartItems().stream()
                .filter(item -> productId.equals(item.getProductId()))
                .findFirst()
                .orElse(null);

        int currentQuantity = existingItem != null && existingItem.getQuantity() != null
                ? existingItem.getQuantity()
                : 0;
        int resultingQuantity = currentQuantity + requiredQuantity;

        if (product.stockQuantity() == null || product.stockQuantity() < resultingQuantity) {
            throw new EntityConstraintViolationException("Insufficient stock for product: " + productId);
        }

        if (existingItem == null) {
            cart.addItem(CartItem.builder()
                    .cart(cart)
                    .productId(product.id())
                    .productTitle(product.title())
                    .productPrice(product.price())
                    .productImageUrl(product.imageUrl())
                    .quantity(requiredQuantity)
                    .build());
        } else {
            existingItem.setQuantity(resultingQuantity);
            updateProductSnapshot(existingItem, product);
        }

        cart.calculateTotalAmount();
        return cart;
    }

    @Transactional
    public CartItem updateQuantity(@NotNull Long cartItemId, @Positive int quantity) {
        CartItem item = getCartItem(cartItemId);
        CatalogProductResponse product = catalogClient.getProduct(item.getProductId());

        if (!"ACTIVE".equals(product.status())) {
            throw new EntityConstraintViolationException("Product is not available");
        }
        if (product.stockQuantity() == null || product.stockQuantity() < quantity) {
            throw new EntityConstraintViolationException("Product has not required stock quantity");
        }

        item.setQuantity(quantity);
        updateProductSnapshot(item, product);
        item.getCart().calculateTotalAmount();

        return cartItemRepository.save(item);
    }

    @Transactional
    public void removeItem(Long userId, Long cartItemId) {
        Cart cart = getCartByUserId(userId);
        cart.getCartItems().removeIf(item -> cartItemId.equals(item.getId()));
        cart.calculateTotalAmount();
        cartRepository.save(cart);
    }

    private CartItem getCartItem(Long cartItemId) {
        return cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new EntityNotFoundException("Cart item not found by id: " + cartItemId));
    }

    @Transactional
    public Cart clearUserCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Cart not found for user ID: " + userId));
        cart.clearItems();
        return cartRepository.save(cart);
    }

    private Cart getOrCreateCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userService.getUserById(userId);
                    return cartRepository.save(Cart.builder()
                            .user(user)
                            .totalAmount(BigDecimal.ZERO)
                            .build());
                });
        hydrateProductSnapshots(cart);
        cart.calculateTotalAmount();
        return cart;
    }

    private void hydrateProductSnapshots(Cart cart) {
        for (CartItem item : cart.getCartItems()) {
            if (item.getProductTitle() == null || item.getProductPrice() == null) {
                updateProductSnapshot(item, catalogClient.getProduct(item.getProductId()));
            }
        }
    }

    private void updateProductSnapshot(CartItem item, CatalogProductResponse product) {
        item.setProductTitle(product.title());
        item.setProductPrice(product.price());
        item.setProductImageUrl(product.imageUrl());
    }

    private Cart getCartByUserId(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Cart not found for user ID: " + userId));
        hydrateProductSnapshots(cart);
        return cart;
    }

    private Cart getCartById(Long id) {
        return cartRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for ID: " + id));
    }

}
