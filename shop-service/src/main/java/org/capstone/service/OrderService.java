package org.capstone.service;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.capstone.domain.Cart;
import org.capstone.domain.CartItem;
import org.capstone.domain.Order;
import org.capstone.domain.OrderItem;
import org.capstone.domain.User;
import org.capstone.domain.enums.OrderStatus;
import org.capstone.util.exception.EntityConstraintViolationException;
import client.CatalogClient;
import client.CatalogProductResponse;
import org.capstone.repository.jpa.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final CatalogClient catalogClient;


    @Transactional
    public Order placeOrder(User user) {
        Cart cart = cartService.getCart(user.getId());
        if (cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
            throw new EntityConstraintViolationException("An order must contain at least one item.");
        }

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.CREATED)
                .build();

        List<OrderItem> orderItems = new ArrayList<>();
        List<ReservedStock> reservations = new ArrayList<>();
        try {
            for (CartItem requestedItem : cart.getSortedCartItems()) {
                Long productId = requestedItem.getProductId();
                Integer quantity = requestedItem.getQuantity();
                CatalogProductResponse product = catalogClient.getProduct(productId);

                if (quantity == null || quantity <= 0) {
                    throw new EntityConstraintViolationException("Invalid quantity for product: " + productId);
                }
                if (!"ACTIVE".equals(product.status())) {
                    throw new EntityConstraintViolationException("Product is no longer available: " + productId);
                }
                ResponseEntity<Void> reservation = catalogClient.reserveStock(productId, quantity);
                if (!reservation.getStatusCode().is2xxSuccessful()) {
                    throw new EntityConstraintViolationException("Insufficient stock for product: " + productId);
                }
                reservations.add(new ReservedStock(productId, quantity));

                orderItems.add(OrderItem.builder()
                        .order(order)
                        .productId(productId)
                        .productTitle(product.title())
                        .sellerProfileId(product.sellerProfileId())
                        .quantity(quantity)
                        .unitPrice(product.price())
                        .build());
            }

            order.setItems(orderItems);
            order.calculateTotal();
            Order savedOrder = orderRepository.save(order);
            cart.clearItems();
            return savedOrder;
        } catch (RuntimeException exception) {
            for (ReservedStock reservation : reservations) {
                try {
                    catalogClient.restoreStock(reservation.productId(), reservation.quantity());
                } catch (RuntimeException restorationFailure) {
                    exception.addSuppressed(restorationFailure);
                }
            }
            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public Order getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + orderId));
    }

    @Transactional(readOnly = true)
    public Order getOrderWithItems(Long orderId) {
        return orderRepository.findWithItemsById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + orderId));
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersHistory(Long userId) {
        return orderRepository.findAllByUserId(userId);
    }


    @Transactional(readOnly = true)
    public List<Order> getIncomingOrders(Long sellerProfileId) {
        return orderRepository.findIncomingOrdersBySellerId(sellerProfileId);
    }

    @Transactional
    public Order updateStatus(Long orderId, Long sellerProfileId, OrderStatus nextStatus) {
        Order order = getOrderById(orderId);
        if (!containsSellerProduct(order, sellerProfileId)) {
            throw new EntityNotFoundException("Order does not contain products from this seller.");
        }
        transition(order, nextStatus);
        if (nextStatus == OrderStatus.CANCELLED) {
            restoreReservedStock(order);
        }
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = getOrderById(orderId);

        transition(order, OrderStatus.CANCELLED);
        restoreReservedStock(order);
        return orderRepository.save(order);
    }

    private void transition(Order order, OrderStatus nextStatus) {
        if (nextStatus == null) {
            throw new IllegalArgumentException("Order status cannot be null.");
        }
        if (order.getStatus() == null) {
            throw new IllegalStateException("Order has no current status.");
        }
        boolean allowed = switch (order.getStatus()) {
            case CREATED -> nextStatus == OrderStatus.IN_PROCESSING || nextStatus == OrderStatus.CANCELLED;
            case IN_PROCESSING -> nextStatus == OrderStatus.SHIPPED || nextStatus == OrderStatus.CANCELLED;
            case SHIPPED -> nextStatus == OrderStatus.COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
        if (!allowed) {
            throw new EntityConstraintViolationException(
                    "Order cannot transition from " + order.getStatus() + " to " + nextStatus + ".");
        }
        order.updateStatus(nextStatus);
    }

    private void restoreReservedStock(Order order) {
        for (OrderItem item : order.getSortedItems()) {
            if (item.getProductId() == null || item.getQuantity() == null) {
                throw new EntityConstraintViolationException("Order contains an invalid item and stock cannot be restored.");
            }
            catalogClient.restoreStock(item.getProductId(), item.getQuantity());
        }
    }

    private boolean containsSellerProduct(Order order, Long sellerProfileId) {
        return order.getItems().stream()
                .anyMatch(item -> sellerProfileId.equals(item.getSellerProfileId()));
    }

    private record ReservedStock(Long productId, Integer quantity) {
    }

    private Order getOrderById(Long orderId) {
        if (orderId == null) {
            throw new EntityNotFoundException("Order ID cannot be null.");
        }
        return orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + orderId));
    }
}
