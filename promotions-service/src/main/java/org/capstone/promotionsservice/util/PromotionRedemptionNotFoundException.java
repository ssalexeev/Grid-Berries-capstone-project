package org.capstone.promotionsservice.util;

public class PromotionRedemptionNotFoundException extends RuntimeException {
    public PromotionRedemptionNotFoundException(Long orderId) {
        super("No promotion redemptions found for order: " + orderId);
    }
}
