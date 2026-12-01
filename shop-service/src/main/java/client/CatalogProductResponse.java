package client;

import java.math.BigDecimal;
import java.util.List;

public record CatalogProductResponse(
        Long id,
        String title,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        String imageUrl,
        String status,
        Long sellerProfileId,
        List<Long> categoryIds
) {
}
