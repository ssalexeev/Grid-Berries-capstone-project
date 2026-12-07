package org.capstone.service;

import client.CatalogClient;
import client.CatalogProductPageResponse;
import client.CatalogProductResponse;
import org.capstone.domain.Order;
import org.capstone.domain.OrderItem;
import org.capstone.domain.User;
import org.capstone.domain.enums.OrderStatus;
import org.capstone.repository.jpa.OrderRepository;
import org.capstone.repository.jpa.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CatalogClient catalogClient;

    @InjectMocks
    private RecommendationService recommendationService;

    @Test
    void recommendationsRankCatalogCategoriesAndExcludePreviouslyPurchasedProducts() {
        User user = User.builder().id(1L).build();
        Order purchase = Order.builder()
                .status(OrderStatus.COMPLETED)
                .items(List.of(OrderItem.builder().productId(5L).quantity(1).build()))
                .build();
        CatalogProductResponse purchased = product(5L, List.of(2L));
        CatalogProductResponse recommendation = product(4L, List.of(2L));
        CatalogProductResponse unrelated = product(6L, List.of(9L));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(orderRepository.findAllByUserId(1L)).thenReturn(List.of(purchase));
        when(orderRepository.findAll()).thenReturn(List.of(purchase));
        when(catalogClient.getProduct(5L)).thenReturn(purchased);
        when(catalogClient.getProducts(0, 100))
                .thenReturn(new CatalogProductPageResponse(List.of(unrelated, purchased, recommendation)));

        List<CatalogProductResponse> products = recommendationService.getRecommendations(1L, 2);

        assertEquals(List.of(recommendation, unrelated), products);
    }

    private CatalogProductResponse product(Long id, List<Long> categoryIds) {
        return new CatalogProductResponse(
                id, "Product " + id, null, BigDecimal.ONE, 5, null, "ACTIVE", 3L, categoryIds);
    }
}
