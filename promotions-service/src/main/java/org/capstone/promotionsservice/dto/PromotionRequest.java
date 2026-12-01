package org.capstone.promotionsservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.capstone.promotionsservice.domain.enums.DiscountType;
import org.capstone.promotionsservice.domain.enums.PromotionScope;
import org.capstone.promotionsservice.domain.enums.PromotionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PromotionRequest(
        @Size(max = 64) String code,
        @NotBlank @Size(max = 150) String name,
        String description,
        @NotNull DiscountType discountType,
        @NotNull @DecimalMin("0.00") BigDecimal discountValue,
        @NotNull PromotionScope scope,
        Long targetId,
        @DecimalMin("0.00") BigDecimal minOrderAmount,
        @NotNull LocalDateTime startsAt,
        @NotNull LocalDateTime endsAt,
        @Positive Integer maxTotalRedemptions,
        @Positive Integer maxUsesPerUser,
        @NotNull PromotionStatus status,
        @NotNull @Positive Long createdByUserId
) {
}
