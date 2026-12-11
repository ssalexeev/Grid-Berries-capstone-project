package org.capstone.controller.seller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import client.CatalogClient;
import client.CatalogProductModerationRequest;
import client.CatalogProductPatchRequest;
import client.CatalogProductRequest;
import client.CatalogProductResponse;
import lombok.extern.slf4j.Slf4j;
import org.capstone.security.AuthenticationService;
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

@Slf4j
@RestController
@RequestMapping("/api/v1/seller")
@RequiredArgsConstructor
public class SellerProductController {
    private final CatalogClient catalogClient;
    private final AuthenticationService authenticationService;

    @GetMapping
    public ResponseEntity<List<CatalogProductResponse>> getProducts() {
        log.info("getProducts");
        Long sellerId = authenticationService.getSellerIdFromAuthenticationContext();
        return ResponseEntity.ok(catalogClient.getProductsBySeller(sellerId));
    }

    @PostMapping
    public ResponseEntity<CatalogProductResponse> createProduct(
            @Valid @RequestBody CatalogProductRequest request) {

        Long sellerId = authenticationService.getSellerIdFromAuthenticationContext();
        CatalogProductResponse createdProduct = catalogClient.createProduct(sellerId, request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdProduct.id())
                .toUri();

        return ResponseEntity.created(location)
                .body(createdProduct);
    }

    @PutMapping("/{productId}")
    public ResponseEntity<CatalogProductResponse> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody CatalogProductRequest request) {
        Long sellerId = authenticationService.getSellerIdFromAuthenticationContext();
        return ResponseEntity.ok(catalogClient.updateProduct(productId, sellerId, request));
    }

    @PatchMapping("/{productId}")
    public ResponseEntity<CatalogProductResponse> patchProduct(
            @PathVariable Long productId,
            @Valid @RequestBody CatalogProductPatchRequest request) {
        return ResponseEntity.ok(catalogClient.patchProduct(productId, request));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long productId) {
        Long sellerId = authenticationService.getSellerIdFromAuthenticationContext();
        catalogClient.deleteProduct(productId, sellerId);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("Product Deleted");
    }

    @PatchMapping("/{productId}/moderation")
    public ResponseEntity<CatalogProductResponse> patchProductStatus(
            @PathVariable Long productId,
            @RequestBody CatalogProductModerationRequest request) {
        return ResponseEntity.ok(catalogClient.moderateProduct(productId, request));
    }
}
