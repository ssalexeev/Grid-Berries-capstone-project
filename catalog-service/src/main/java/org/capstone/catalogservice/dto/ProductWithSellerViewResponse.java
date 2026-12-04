package org.capstone.catalogservice.dto;

import java.math.BigDecimal;

public interface ProductWithSellerViewResponse {
    Long getId();
    String getTitle();
    BigDecimal getPrice();
    Long getSellerProfileId();
}
