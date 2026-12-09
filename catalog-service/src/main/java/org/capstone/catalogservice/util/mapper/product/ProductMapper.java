package org.capstone.catalogservice.util.mapper.product;

import org.capstone.catalogservice.domain.Category;
import org.capstone.catalogservice.domain.Product;
import org.capstone.catalogservice.dto.request.product.ProductCreateRequest;
import org.capstone.catalogservice.dto.request.product.ProductUpdateRequest;
import org.capstone.catalogservice.dto.response.ProductResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "sellerProfileId", ignore = true)
    @Mapping(target = "categories", source = "categoryIds")
    @Mapping(target = "createdAt", ignore = true)
    Product toEntity(ProductCreateRequest createRequest);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "sellerProfileId", ignore = true)
    @Mapping(target = "categories", source = "categoryIds")
    @Mapping(target = "createdAt", ignore = true)
    Product toEntity(ProductUpdateRequest updateRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sellerProfileId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "categories", ignore = true)
    void updateEntity(@MappingTarget Product existing, Product patchData);

    @Mapping(target = "categoryIds", source = "categories")
    ProductResponse toResponse(Product product);

    default List<Long> mapCategoryIds(Set<Category> categories) {
        if (categories == null) {
            return null;
        }
        return categories.stream()
                .map(Category::getId)
                .toList();
    }

    default Set<Category> mapCategoryIds(List<Long> categoryIds) {
        if (categoryIds == null) {
            return null;
        }
        return categoryIds.stream()
                .filter(Objects::nonNull)
                .map(id -> Category.builder().id(id).build())
                .collect(Collectors.toSet());
    }
}
