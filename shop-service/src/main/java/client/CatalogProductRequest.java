package client;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;
import java.util.List;

public record CatalogProductRequest(
        @NotBlank @Size(max = 255)
        String title,
        @Size(max = 2000)
        String description,
        @NotNull @DecimalMin("0.0")
        BigDecimal price,
        @NotNull @Min(0)
        Integer stockQuantity,
        @URL
        String imageUrl,
        @NotEmpty
        List<Long> categoryIds
) {
}
