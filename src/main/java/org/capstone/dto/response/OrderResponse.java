package org.capstone.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.capstone.domain.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Builder
public record OrderResponse(
        Long id,
        OrderStatus status,
        BigDecimal totalAmount,
        String currency, // See point #3
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<OrderItemResponse> items
) {
    // Defensive copy to prevent external list mutation
    public OrderResponse {
        items = items == null ? List.of() : List.copyOf(items);
    }

    @Builder
    public record OrderItemResponse(
            Long productId,
            String productTitle,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal subtotal
    ) {}
}