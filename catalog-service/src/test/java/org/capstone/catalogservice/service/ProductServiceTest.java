package org.capstone.catalogservice.service;

import org.capstone.catalogservice.domain.Category;
import org.capstone.catalogservice.domain.Product;
import org.capstone.catalogservice.domain.enums.ProductStatus;
import org.capstone.catalogservice.dto.response.ProductResponse;
import org.capstone.catalogservice.repository.jpa.CategoryRepository;
import org.capstone.catalogservice.repository.jpa.ProductRepository;
import org.capstone.catalogservice.service.search.ProductSearchCriteria;
import org.capstone.catalogservice.util.mapper.product.ProductMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductService productService;

    @Test
    void createProductSetsPendingModerationAndPersistsCategories() {
        Category category = Category.builder().id(2L).name("Fruit").build();
        Product product = validProduct();
        product.setCategories(Set.of(category));
        //when(categoryRepository.existsById(2L)).thenReturn(true);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product created = productService.createProduct(1L, product);

        assertEquals(ProductStatus.PENDING_MODERATION, created.getStatus());
        assertEquals(1L, created.getSellerProfileId());
        assertEquals(Set.of(category), created.getCategories());
        verify(productRepository).save(product);
    }

    @Test
    void getProductsSliceDelegatesSearchToRepository() {
        Product match = validProduct();
        match.setId(3L);
        match.setTitle("Fresh strawberries");
        match.setStatus(ProductStatus.ACTIVE);
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Product> expected = new PageImpl<>(List.of(match), pageable, 1);
        ProductResponse response = ProductResponse.builder().id(3L).title("Fresh strawberries").build();
        when(productMapper.toResponse(match)).thenReturn(response);
        when(productRepository.findAll(any(Specification.class), any(PageRequest.class))).thenReturn(expected);

        Slice<ProductResponse> actual = productService.getProductsSlice(
                ProductSearchCriteria.builder()
                        .query("strawberry")
                        .categoryIds(List.of(2L))
                        .minPrice(new BigDecimal("4.00"))
                        .maxPrice(new BigDecimal("10.00"))
                        .build(),
                pageable);

        assertEquals(List.of(response), actual.getContent());
    }

    @Test
    void updateProductRejectsListingsOwnedByAnotherSeller() {
        Product existing = validProduct();
        existing.setId(5L);
        existing.setSellerProfileId(1L);
        when(productRepository.findById(5L)).thenReturn(Optional.of(existing));

        assertThrows(IllegalStateException.class, () -> productService.updateProduct(9L, 5L, validProductWithId(5L)));
    }

    private Product validProduct() {
        return Product.builder()
                .title("Strawberries")
                .price(new BigDecimal("5.00"))
                .stockQuantity(10)
                .build();
    }

    private Product validProductWithId(Long id) {
        Product product = validProduct();
        product.setId(id);
        return product;
    }

}
