package org.capstone.promotionsservice.util;

public class PromotionNotFoundException extends RuntimeException {
    public PromotionNotFoundException(Long id) {
        super("Promotion not found: " + id);
    }
}
