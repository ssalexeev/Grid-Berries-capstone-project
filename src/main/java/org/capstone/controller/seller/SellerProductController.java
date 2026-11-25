package org.capstone.controller.seller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.capstone.domain.Product;
import org.capstone.dto.request.product.ProductCreateRequest;
import org.capstone.dto.request.product.ProductModerateStatusRequest;
import org.capstone.dto.response.ProductResponse;
import org.capstone.security.AuthenticationService;
import org.capstone.service.ProductService;
import org.capstone.util.mapper.product.ProductMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/seller")
@RequiredArgsConstructor
public class SellerProductController {
    private final ProductService productService;
    private final ProductMapper productMapper;
    private final AuthenticationService authenticationService;

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getProducts(){
        Long sellerId = authenticationService.getSellerIdFromAuthenticationContext();
        List<ProductResponse> products = productService.getProductsResponseBySeller(sellerId);

        return ResponseEntity.ok(products);

    }

    @PostMapping
    public ResponseEntity<?> createProduct(@Valid @RequestBody ProductCreateRequest request) {
        Long sellerId = authenticationService.getSellerIdFromAuthenticationContext();
        Product productEntity = productMapper.toEntity(request);

        Product createProduct = productService.createProduct(sellerId, productEntity);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createProduct.getId())
                .toUri();

        return ResponseEntity.created(location)
                .body(productMapper.toResponse(createProduct));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long productId, @Valid @RequestBody ProductCreateRequest request) {
        Product product = productMapper.toEntity(request);

        Product updateProduct = productService.updateProduct(authenticationService.getSellerIdFromAuthenticationContext(), productId, product);

        return ResponseEntity.ok(productMapper.toResponse(updateProduct));
    }

    @PatchMapping("/{productId}")
    public ResponseEntity<ProductResponse> patchProduct(@PathVariable Long productId, @Valid @RequestBody ProductCreateRequest request) {
        Product patchData = productMapper.toEntity(request);
        Product patchProduct = productService.patchProduct(productId, patchData);

        return ResponseEntity.ok(productMapper.toResponse(patchProduct));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long productId) {
        Long sellerId = authenticationService.getSellerIdFromAuthenticationContext();
        productService.deleteProduct(sellerId, productId);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("Product Deleted");
    }

    @PatchMapping("/{productId}/moderation")
    public ResponseEntity<ProductResponse> patchProductStatus(@PathVariable Long productId, @RequestBody ProductModerateStatusRequest request) {
        Product product = productService.moderateProductStatus(productId, request.getStatus());

        return ResponseEntity.ok(productMapper.toResponse(product));
    }
}
