package org.capstone.dto;

import java.math.BigDecimal;

public interface ProductWithSellerViewResponse {
    Long getId();
    String getTitle();
    BigDecimal getPrice();
    SellerInfo getSellerProfile();

    interface SellerInfo {
        Long getId();
        String getStoreName();
    }
}
