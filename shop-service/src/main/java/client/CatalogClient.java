package client;

import client.fallback.CatalogClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;

@FeignClient(
        name = "catalog-service",
        path = "/api/v1",
        fallbackFactory = CatalogClientFallbackFactory.class
)
public interface CatalogClient {
    @GetMapping("/products/{productId}")
    CatalogProductResponse getProduct(@PathVariable Long productId);

    @GetMapping("/products")
    CatalogProductPageResponse getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size);

    @GetMapping("/seller/{sellerProfileId}")
    List<CatalogProductResponse> getProductsBySeller(@PathVariable Long sellerProfileId);

    @PostMapping("/products")
    CatalogProductResponse createProduct(
            @RequestParam Long sellerProfileId,
            @RequestBody CatalogProductRequest request);

    @PutMapping("/products/{productId}")
    CatalogProductResponse updateProduct(
            @PathVariable Long productId,
            @RequestParam Long sellerProfileId,
            @RequestBody CatalogProductRequest request);

    @PatchMapping("/products/{productId}")
    CatalogProductResponse patchProduct(
            @PathVariable Long productId,
            @RequestBody CatalogProductPatchRequest request);

    @DeleteMapping("/products/{productId}")
    void deleteProduct(@PathVariable Long productId, @RequestParam Long sellerProfileId);

    @PatchMapping("/products/{productId}/moderation")
    CatalogProductResponse moderateProduct(
            @PathVariable Long productId,
            @RequestBody CatalogProductModerationRequest request);

    @PostMapping("/products/{productId}/stock/reserve")
    ResponseEntity<Void> reserveStock(@PathVariable Long productId, @RequestParam int quantity);

    @PostMapping("/products/{productId}/stock/restore")
    void restoreStock(@PathVariable Long productId, @RequestParam int quantity);

    @PatchMapping("/products/sellers/{sellerProfileId}/suspend")
    void suspendSellerProducts(@PathVariable Long sellerProfileId);

}
