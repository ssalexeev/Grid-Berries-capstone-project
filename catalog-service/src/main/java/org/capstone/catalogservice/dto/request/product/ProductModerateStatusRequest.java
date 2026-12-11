package org.capstone.catalogservice.dto.request.product;

import lombok.Getter;
import lombok.Setter;
import org.capstone.catalogservice.domain.enums.ProductStatus;

@Getter
@Setter
public class ProductModerateStatusRequest {
    private ProductStatus status;
}
