package org.capstone.catalogservice.controller.product;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.capstone.catalogservice.domain.Product;
import org.capstone.catalogservice.dto.response.ProductResponse;
import org.capstone.catalogservice.dto.response.SliceResponse;
import org.capstone.catalogservice.service.ProductService;
import org.capstone.catalogservice.service.search.ProductSearchCriteria;
import org.capstone.catalogservice.util.mapper.product.ProductMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductsController {
    private final ProductService productService;
    private final ProductMapper productMapper;

    @GetMapping
    public ResponseEntity<SliceResponse<ProductResponse>> getProducts(
            @ModelAttribute ProductSearchCriteria criteria,
            @PageableDefault(size = 15, sort = "createdAt", direction = Sort.Direction.ASC) Pageable pageable) {
        Slice<ProductResponse> slice = productService.getProductsSlice(criteria, pageable);

        return ResponseEntity.ok(new SliceResponse<>(slice));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable Long productId) {
        Product product = productService.getProductById(productId);

        return ResponseEntity.ok(productMapper.toResponse(product));
    }

}
