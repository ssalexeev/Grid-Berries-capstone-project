package org.capstone.service;

import client.CatalogClient;
import client.CatalogProductResponse;
import org.capstone.domain.Cart;
import org.capstone.domain.CartItem;
import org.capstone.domain.Order;
import org.capstone.domain.OrderItem;
import org.capstone.domain.User;
import org.capstone.domain.enums.OrderStatus;
import org.capstone.repository.jpa.OrderRepository;
import org.capstone.util.exception.EntityConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CartService cartService;
    @Mock
    private CatalogClient catalogClient;

    @InjectMocks
    private OrderService orderService;

    @Test
    void placeOrderReservesCatalogStockAndSnapshotsCatalogDetails() {
        User user = User.builder().id(1L).build();
        Cart cart = Cart.builder().cartItems(new ArrayList<>(List.of(
                CartItem.builder().productId(4L).quantity(2).build()))).build();
        when(cartService.getCart(1L)).thenReturn(cart);
        when(catalogClient.getProduct(4L)).thenReturn(product());
        when(catalogClient.reserveStock(4L, 2)).thenReturn(ResponseEntity.<Void>noContent().build());
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(7L);
            order.getItems().get(0).setId(9L);
            return order;
        });

        Order order = orderService.placeOrder(user);

        assertEquals(OrderStatus.CREATED, order.getStatus());
        assertEquals(new BigDecimal("15.00"), order.getTotalAmount());
        assertEquals("Strawberries", order.getItems().get(0).getProductTitle());
        assertEquals(3L, order.getItems().get(0).getSellerProfileId());
        verify(catalogClient).reserveStock(4L, 2);
    }

    @Test
    void placeOrderRejectsInsufficientCatalogStock() {
        User user = User.builder().id(1L).build();
        when(cartService.getCart(1L)).thenReturn(Cart.builder().cartItems(new ArrayList<>(List.of(
                CartItem.builder().productId(4L).quantity(2).build()))).build());
        when(catalogClient.getProduct(4L)).thenReturn(product());
        when(catalogClient.reserveStock(4L, 2)).thenReturn(ResponseEntity.status(409).<Void>build());

        assertThrows(EntityConstraintViolationException.class, () -> orderService.placeOrder(user));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void sellerCancellationRestoresCatalogStock() {
        Order order = Order.builder()
                .id(7L)
                .status(OrderStatus.CREATED)
                .items(List.of(OrderItem.builder()
                        .productId(4L)
                        .sellerProfileId(3L)
                        .quantity(2)
                        .build()))
                .build();
        when(orderRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);

        Order cancelled = orderService.updateStatus(7L, 3L, OrderStatus.CANCELLED);

        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
        verify(catalogClient).restoreStock(4L, 2);
    }

    @Test
    void completedOrderCannotBeCancelled() {
        Order order = Order.builder().id(7L).status(OrderStatus.COMPLETED).items(List.of()).build();
        when(orderRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(order));

        assertThrows(IllegalStateException.class, () -> orderService.cancelOrder(7L));
    }

    private CatalogProductResponse product() {
        return new CatalogProductResponse(
                4L, "Strawberries", null, new BigDecimal("7.50"), 8, null,
                "ACTIVE", 3L, List.of(2L));
    }
}
