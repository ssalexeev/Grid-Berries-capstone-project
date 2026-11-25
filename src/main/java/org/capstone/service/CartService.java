package org.capstone.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.capstone.domain.Cart;
import org.capstone.domain.CartItem;
import org.capstone.domain.Product;
import org.capstone.domain.User;
import org.capstone.repository.jpa.CartItemRepository;
import org.capstone.repository.jpa.CartRepository;
import org.capstone.repository.jpa.ProductRepository;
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
    private final ProductService productService;
    private final ProductRepository productRepository;


    // todo  create a cart context and validate it through validators?
    @Transactional
    public Cart getCart(Long userId) {
        return getOrCreateCart(userId);
    }

    @Transactional
    public Cart addItem(@NotNull Long userId, @NotNull Long productId,@NotNull @Positive Integer requiredQuantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + productId));
        if (!product.isAvailable()) {
            throw new EntityConstraintViolationException("Product is not available");
        }

        Cart cart = getOrCreateCart(userId);
        CartItem existingItem = cart.getCartItems().stream()
                .filter(item -> item.getProduct() != null && product.getId().equals(item.getProduct().getId()))
                .findFirst()
                .orElse(null);

        int currentQuantity = existingItem != null && existingItem.getQuantity() != null
                ? existingItem.getQuantity()
                : 0;
        int resultingQuantity = currentQuantity + requiredQuantity;

        if (!product.hasRequiredStockQuantity(resultingQuantity)) {
            throw new EntityConstraintViolationException("Insufficient stock for product: " + productId);
        }

        if (existingItem == null) {
            cart.addItem(CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(requiredQuantity)
                    .build());
        } else {
            existingItem.setQuantity(resultingQuantity);
        }

        cart.calculateTotalAmount();
        return cart;
    }

    @Transactional
    public CartItem updateQuantity(@NotNull Long cartItemId, @Positive int quantity) {
        CartItem item = getCartItem(cartItemId);
        Product product = productService.getProductById(item.getProduct().getId());

        if (!product.isAvailable()) {
            throw new EntityConstraintViolationException("Product is not available");
        }
        if (!product.hasRequiredStockQuantity(quantity)) {
            throw new EntityConstraintViolationException("Product has not required stock quantity");
        }

        item.setQuantity(quantity);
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
        Cart cart = getCartByUserId(userId);
        cart.clearItems();
        return cartRepository.save(cart);
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userService.getUserById(userId);
                    return cartRepository.save(Cart.builder()
                            .user(user)
                            .totalAmount(BigDecimal.ZERO)
                            .build());
                });
    }

    private Cart getCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Cart not found for user ID: " + userId));
    }

    private Cart getCartById(Long id) {
        return cartRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for ID: " + id));
    }

}
