package org.capstone.promotionsservice.dto;

import org.capstone.promotionsservice.domain.enums.DiscountType;
import org.capstone.promotionsservice.domain.enums.PromotionScope;
import org.capstone.promotionsservice.domain.enums.PromotionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PromotionResponse(
        Long id,
        String code,
        String name,
        String description,
        DiscountType discountType,
        BigDecimal discountValue,
        PromotionScope scope,
        Long targetId,
        BigDecimal minOrderAmount,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        Integer maxTotalRedemptions,
        Integer maxUsesPerUser,
        PromotionStatus status,
        Long createdByUserId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
