package org.capstone.promotionsservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ReservePromotionRequest(
        @NotNull @Positive Long promotionId,
        @NotNull @Positive Long userId,
        @NotNull @Positive Long orderId,
        @NotBlank @Size(max = 128) String idempotencyKey,
        @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal discountAmount
) {
}
