package org.capstone.util.mapper.cart;


import org.capstone.domain.Cart;
import org.capstone.domain.CartItem;
import org.capstone.dto.response.CartResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {
    @Mapping(source = "cartItems", target = "items")
    CartResponse toResponse(Cart cart);

    @Mapping(target = "product", expression = "java(toProductResponse(cartItem))")
    CartResponse.CartItemResponse toCartItemResponse(CartItem cartItem);

    default CartResponse.ProductResponse toProductResponse(CartItem cartItem) {
        return new CartResponse.ProductResponse(
                cartItem.getProductId(),
                cartItem.getProductTitle(),
                cartItem.getProductPrice(),
                cartItem.getProductImageUrl());
    }
}
