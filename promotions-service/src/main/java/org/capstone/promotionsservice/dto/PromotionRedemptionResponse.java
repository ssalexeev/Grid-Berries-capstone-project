package org.capstone.promotionsservice.dto;

import org.capstone.promotionsservice.domain.enums.RedemptionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PromotionRedemptionResponse(
        Long id,
        Long promotionId,
        Long userId,
        Long orderId,
        String idempotencyKey,
        BigDecimal discountAmount,
        RedemptionStatus status,
        LocalDateTime redeemedAt,
        LocalDateTime updatedAt
) {
}
