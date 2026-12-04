package org.capstone.service;

import lombok.RequiredArgsConstructor;
import org.capstone.domain.Order;
import org.capstone.domain.OrderItem;
import org.capstone.domain.enums.OrderStatus;
import org.capstone.repository.jpa.OrderRepository;
import org.capstone.repository.jpa.UserRepository;
import client.CatalogClient;
import client.CatalogProductResponse;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RecommendationService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CatalogClient catalogClient;

    public List<CatalogProductResponse> getRecommendations(Long userId, int limit) {
        if (userId == null || userRepository.findById(userId).isEmpty()) {
            throw new IllegalArgumentException("A valid user ID is required.");
        }
        if (limit < 1) {
            throw new IllegalArgumentException("Recommendation limit must be positive.");
        }

        Map<Long, Integer> categoryAffinity = new HashMap<>();
        Set<Long> purchasedProductIds = new HashSet<>();
        for (Order order : orderRepository.findAllByUserId(userId)) {
            collectOrderSignals(order, categoryAffinity, purchasedProductIds);
        }

        Map<Long, Integer> popularity = new HashMap<>();
        for (Order order : orderRepository.findAll()) {
            if (order.getStatus() != OrderStatus.CANCELLED) {
                for (OrderItem item : order.getItems()) {
                    if (item.getProductId() != null) {
                        popularity.merge(item.getProductId(), quantity(item), Integer::sum);
                    }
                }
            }
        }

        return catalogClient.getProducts(0, 100).content().stream()
                .filter(product -> "ACTIVE".equals(product.status()))
                .filter(product -> !purchasedProductIds.contains(product.id()))
                .sorted(Comparator
                        .comparingInt((CatalogProductResponse product) -> categoryScore(product, categoryAffinity))
                        .thenComparingInt(product -> popularity.getOrDefault(product.id(), 0))
                        .reversed()
                        .thenComparing(CatalogProductResponse::id))
                .limit(limit)
                .toList();
    }

    private void collectOrderSignals(
            Order order,
            Map<Long, Integer> categoryAffinity,
            Set<Long> purchasedProductIds) {
        if (order.getStatus() == OrderStatus.CANCELLED) {
            return;
        }
        for (OrderItem item : order.getItems()) {
            Long productId = item.getProductId();
            if (productId == null) {
                continue;
            }
            purchasedProductIds.add(productId);
            CatalogProductResponse product = catalogClient.getProduct(productId);
            for (Long categoryId : product.categoryIds() == null ? List.<Long>of() : product.categoryIds()) {
                if (categoryId != null) {
                    categoryAffinity.merge(categoryId, quantity(item), Integer::sum);
                }
            }
        }
    }

    private int categoryScore(CatalogProductResponse product, Map<Long, Integer> categoryAffinity) {
        return (product.categoryIds() == null ? List.<Long>of() : product.categoryIds()).stream()
                .mapToInt(categoryId -> categoryAffinity.getOrDefault(categoryId, 0))
                .sum();
    }

    private int quantity(OrderItem item) {
        return item.getQuantity() == null ? 1 : item.getQuantity();
    }
}
