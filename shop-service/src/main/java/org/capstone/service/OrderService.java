package org.capstone.service;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.capstone.domain.Cart;
import org.capstone.domain.CartItem;
import org.capstone.domain.Order;
import org.capstone.domain.OrderItem;
import org.capstone.domain.Product;
import org.capstone.domain.User;
import org.capstone.domain.enums.OrderStatus;
import org.capstone.repository.jpa.OrderRepository;
import org.capstone.repository.jpa.ProductRepository;
import org.capstone.repository.jpa.SellerProfileRepository;
import org.capstone.repository.jpa.UserRepository;
import org.capstone.util.exception.EntityConstraintViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;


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

        for (CartItem requestedItem : cart.getSortedCartItems()) {
            Product product = requestedItem.getProduct();
            Integer quantity = requestedItem.getQuantity();

            if (quantity == null || quantity <= 0) {
                throw new EntityConstraintViolationException("Invalid quantity for product: " + product.getId());
            }
            if (!product.isAvailable()) {
                throw new EntityConstraintViolationException("Product is no longer available: " + product.getId());
            }
            if (productRepository.reserveStockIfAvailable(product.getId(), quantity) != 1) {
                throw new EntityConstraintViolationException("Insufficient stock for product: " + product.getId());
            }

            orderItems.add(OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(quantity)
                    .unitPrice(product.getPrice())
                    .build());
        }

        order.setItems(orderItems);
        order.calculateTotal();
        Order savedOrder = orderRepository.save(order);

        cart.clearItems();

        return savedOrder;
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
            if (item.getProduct() == null || item.getProduct().getId() == null || item.getQuantity() == null) {
                throw new EntityConstraintViolationException("Order contains an invalid item and stock cannot be restored.");
            }
            productRepository.restoreStockQuantity(item.getProduct().getId(), item.getQuantity());
        }
    }

    private boolean containsSellerProduct(Order order, Long sellerProfileId) {
        return order.getItems().stream()
                .map(OrderItem::getProduct)
                .anyMatch(product -> product != null
                        && product.getSellerProfile() != null
                        && sellerProfileId.equals(product.getSellerProfile().getId()));
    }

    private Order getOrderById(Long orderId) {
        if (orderId == null) {
            throw new EntityNotFoundException("Order ID cannot be null.");
        }
        return orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with ID: " + orderId));
    }
}
