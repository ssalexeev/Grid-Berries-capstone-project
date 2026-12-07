package org.capstone.catalogservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.capstone.catalogservice.domain.Product;
import org.capstone.catalogservice.dto.request.product.ProductCreateRequest;
import org.capstone.catalogservice.dto.request.product.ProductModerateStatusRequest;
import org.capstone.catalogservice.dto.request.product.ProductUpdateRequest;
import org.capstone.catalogservice.dto.response.ProductResponse;
import org.capstone.catalogservice.service.ProductService;
import org.capstone.catalogservice.util.mapper.product.ProductMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
@Transactional
public class CatalogProductOperationsController {
    private final ProductService productService;
    private final ProductMapper productMapper;

    @PostMapping("/products")
    public ResponseEntity<ProductResponse> createProduct(
            @RequestParam Long sellerProfileId,
            @Valid @RequestBody ProductCreateRequest request) {
        Product product = productService.createProduct(sellerProfileId, productMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(productMapper.toResponse(product));
    }

    @PutMapping("/products/{productId}")
    public ProductResponse updateProduct(
            @PathVariable Long productId,
            @RequestParam Long sellerProfileId,
            @Valid @RequestBody ProductCreateRequest request) {
        return productMapper.toResponse(productService.updateProduct(
                sellerProfileId, productId, productMapper.toEntity(request)));
    }

    @PatchMapping("/products/{productId}")
    public ProductResponse patchProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductUpdateRequest request) {
        return productMapper.toResponse(productService.patchProduct(
                productId, productMapper.toEntity(request)));
    }

    @DeleteMapping("/products/{productId}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long productId,
            @RequestParam Long sellerProfileId) {
        productService.deleteProduct(sellerProfileId, productId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/products/{productId}/moderation")
    public ProductResponse moderateProduct(
            @PathVariable Long productId,
            @RequestBody ProductModerateStatusRequest request) {
        return productMapper.toResponse(productService.moderateProductStatus(productId, request.getStatus()));
    }

    @PostMapping("/products/{productId}/stock/reserve")
    public ResponseEntity<Void> reserveStock(
            @PathVariable Long productId,
            @RequestParam int quantity) {
        return productService.reserveStock(productId, quantity)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @PostMapping("/products/{productId}/stock/restore")
    public ResponseEntity<Void> restoreStock(
            @PathVariable Long productId,
            @RequestParam int quantity) {
        productService.restoreStock(productId, quantity);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/seller/{sellerProfileId}")
    public List<ProductResponse> getProductsBySeller(@PathVariable Long sellerProfileId) {
        log.info("Getting products by sellerProfileId {}", sellerProfileId);
        return productService.getProductsResponseBySeller(sellerProfileId);
    }

    @PatchMapping("/products/sellers/{sellerProfileId}/suspend")
    public ResponseEntity<Void> suspendSellerProducts(@PathVariable Long sellerProfileId) {
        productService.suspendProductsForSeller(sellerProfileId);
        return ResponseEntity.noContent().build();
    }
}
