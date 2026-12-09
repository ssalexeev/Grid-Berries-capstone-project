package org.capstone.util.mapper.order;

import org.capstone.domain.Order;
import org.capstone.domain.OrderItem;
import org.capstone.dto.request.PlaceOrderRequest;
import org.capstone.dto.response.OrderResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "user", ignore = true)
    Order toEntity(PlaceOrderRequest placeOrderRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unitPrice", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "productId", source = "productId")
    @Mapping(target = "productTitle", ignore = true)
    @Mapping(target = "sellerProfileId", ignore = true)
    OrderItem toEntity(PlaceOrderRequest.OrderItemRequest itemRequest);

    @Mapping(target = "items", source = "items")
    OrderResponse toResponse(Order order);

    @Mapping(target = "productId", source = "productId")
    @Mapping(target = "productTitle", source = "productTitle")
    @Mapping(target = "subtotal", expression = "java(calculateSubtotal(item))")
    OrderResponse.OrderItemResponse toResponse(OrderItem item);

    default BigDecimal calculateSubtotal(OrderItem item) {
        if (item == null || item.getUnitPrice() == null || item.getQuantity() == null) {
            return BigDecimal.ZERO;
        }
        return item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
    }
}
