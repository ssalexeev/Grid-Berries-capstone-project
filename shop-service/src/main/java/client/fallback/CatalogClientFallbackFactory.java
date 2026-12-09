package client.fallback;

import client.CatalogClient;
import client.CatalogProductModerationRequest;
import client.CatalogProductPageResponse;
import client.CatalogProductPatchRequest;
import client.CatalogProductRequest;
import client.CatalogProductResponse;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;



import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;

@Component
public class CatalogClientFallbackFactory implements FallbackFactory<CatalogClient> {

    private static final Logger log = LoggerFactory.getLogger(CatalogClientFallbackFactory.class);

    @Override
    public CatalogClient create(Throwable cause) {
        log.warn("CatalogClient fallback triggered. Cause: {}", cause != null ? cause.getMessage() : "unknown", cause);

        return new CatalogClient() {

            @Override
            public CatalogProductResponse getProduct(Long productId) {
                return null;
            }

            @Override
            public CatalogProductPageResponse getProducts(int page, int size) {
                return null;
            }

            @Override
            public List<CatalogProductResponse> getProductsBySeller(Long sellerProfileId) {
                return Collections.emptyList();
            }

            @Override
            public CatalogProductResponse createProduct(Long sellerProfileId, CatalogProductRequest request) {
                throw unavailable("Cannot create product while catalog-service is unavailable", cause);
            }

            @Override
            public CatalogProductResponse updateProduct(Long productId, Long sellerProfileId, CatalogProductRequest request) {
                throw unavailable("Cannot update product while catalog-service is unavailable", cause);
            }

            @Override
            public CatalogProductResponse patchProduct(Long productId, CatalogProductPatchRequest request) {
                throw unavailable("Cannot patch product while catalog-service is unavailable", cause);
            }

            @Override
            public void deleteProduct(Long productId, Long sellerProfileId) {
                throw unavailable("Cannot delete product while catalog-service is unavailable", cause);
            }

            @Override
            public CatalogProductResponse moderateProduct(Long productId, CatalogProductModerationRequest request) {
                throw unavailable("Cannot moderate product while catalog-service is unavailable", cause);
            }

            @Override
            public ResponseEntity<Void> reserveStock(Long productId, int quantity) {
                throw unavailable("Cannot reserve stock while catalog-service is unavailable", cause);
            }

            @Override
            public void restoreStock(Long productId, int quantity) {
                throw unavailable("Cannot restore stock while catalog-service is unavailable", cause);
            }

            @Override
            public void suspendSellerProducts(Long sellerProfileId) {
                throw unavailable("Cannot suspend seller products while catalog-service is unavailable", cause);
            }

            private ResponseStatusException unavailable(String message, Throwable rootCause) {
                return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, message, rootCause);
            }
        };
    }
}