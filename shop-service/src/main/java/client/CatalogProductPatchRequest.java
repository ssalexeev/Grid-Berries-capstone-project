package client;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;
import java.util.List;

public record CatalogProductPatchRequest(
        @Size(max = 255) String title,
        @Size(max = 2000) String description,
        @DecimalMin("0.0") BigDecimal price,
        @Min(0) Integer stockQuantity,
        @URL String imageUrl,
        List<Long> categoryIds
) {
}
