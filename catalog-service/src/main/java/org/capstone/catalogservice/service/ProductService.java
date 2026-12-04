package org.capstone.catalogservice.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.capstone.catalogservice.domain.Category;
import org.capstone.catalogservice.domain.Product;
import org.capstone.catalogservice.domain.enums.ProductStatus;
import org.capstone.catalogservice.dto.response.ProductResponse;
import org.capstone.catalogservice.service.search.ProductSearchCriteria;
import org.capstone.catalogservice.repository.jpa.CategoryRepository;
import org.capstone.catalogservice.repository.jpa.ProductRepository;
import org.capstone.catalogservice.service.search.ProductSpecifications;
import org.capstone.catalogservice.util.mapper.product.ProductMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;


    @Transactional(readOnly = true)
    public Slice<ProductResponse> getProductsSlice(ProductSearchCriteria criteria, Pageable pageable) {
        Specification<Product> specification = ProductSpecifications.withFilters(criteria);
        return productRepository.findAll(specification, pageable).map(productMapper::toResponse);
    }

    @Transactional
    public Product createProduct(Long sellerProfileId, Product product) {
        if (sellerProfileId == null || sellerProfileId <= 0) {
            throw new IllegalArgumentException("Seller profile ID must be positive.");
        }
        product.setSellerProfileId(sellerProfileId);

        product.getCategories().forEach(category -> {
            if (!categoryRepository.existsById(category.getId())) {
                throw new EntityNotFoundException("Category not found by id: " + category.getId());
            }
        });

        return productRepository.save(product);
    }

    @Transactional
    public Product updateProduct(Long sellerProfileId, Long productId, Product changes) {
        if (changes == null || productId == null) {
            throw new IllegalArgumentException("Product and product ID are required.");
        }
        Product existing = getProductById(productId);
        requireSellerOwnership(existing, sellerProfileId);

        existing.setTitle(changes.getTitle());
        existing.setDescription(changes.getDescription());
        existing.setPrice(changes.getPrice());
        existing.setStockQuantity(changes.getStockQuantity());
        existing.setImageUrl(changes.getImageUrl());
        existing.setCategories(changes.getCategories());

        return productRepository.save(existing);
    }

    @Transactional
    public Product patchProduct(Long productId, Product patchProduct) {
        Product existing = getProductById(productId);

        productMapper.updateEntity(existing, patchProduct);

        if (patchProduct.getCategories() != null) {
            syncCategories(existing, patchProduct.getCategories());
        }

        return productRepository.save(existing);
    }

    private void syncCategories(Product existing, Set<Category> incomingCategories) {
        Set<Long> targetIds = incomingCategories.stream()
                .map(Category::getId)
                .collect(Collectors.toSet());

        List<Category> foundCategories = categoryRepository.findAllById(targetIds);
        if (foundCategories.size() != targetIds.size()) {
            throw new EntityNotFoundException("One or more category IDs are invalid");
        }

        Set<Category> targetCategories = new HashSet<>(foundCategories);

        for (Category current : new HashSet<>(existing.getCategories())) {
            if (!targetCategories.contains(current)) {
                existing.removeCategory(current);
            }
        }

        for (Category target : targetCategories) {
            if (!existing.getCategories().contains(target)) {
                existing.addCategory(target);
            }
        }

    }

    @Transactional(readOnly = true)
    public Product getProductById(Long productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null.");
        }

        return productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with ID: " + productId));
    }
    @Transactional
    public boolean reserveStock(Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Reserved quantity must be positive.");
        }
        return productRepository.reserveStockIfAvailable(productId, quantity) == 1;
    }

    @Transactional
    public void restoreStock(Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Restored quantity must be positive.");
        }
        if (productRepository.restoreStockQuantity(productId, quantity) != 1) {
            throw new EntityNotFoundException("Product not found with ID: " + productId);
        }
    }


    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsResponseBySeller(Long sellerProfileId) {
        List<Product> products = productRepository.findAllBySellerProfileId(sellerProfileId);

        return products.stream()
                .map(productMapper::toResponse)
                .toList();
    }


    @Transactional
    public void deleteProduct(Long sellerProfileId, Long productId) {
        Product product = getProductById(productId);
        requireSellerOwnership(product, sellerProfileId);
        productRepository.delete(product);
    }

    @Transactional
    public Product moderateProductStatus(Long productId, ProductStatus status) {
        if (status != ProductStatus.ACTIVE && status != ProductStatus.SUSPENDED) {
            throw new IllegalArgumentException("Moderated products must be approved or suspended.");
        }
        Product product = getProductById(productId);
        product.setStatus(status);
        return productRepository.save(product);
    }

    @Transactional
    public void suspendProductsForSeller(Long sellerProfileId) {
        if (sellerProfileId == null) {
            throw new IllegalArgumentException("Seller profile ID cannot be null.");
        }
        for (Product product : productRepository.findAllBySellerProfileId(sellerProfileId)) {
            product.setStatus(ProductStatus.SUSPENDED);
            productRepository.save(product);
        }
    }

    private void requireSellerOwnership(Product product, Long sellerProfileId) {
        if (product.getSellerProfileId() == null || !sellerProfileId.equals(product.getSellerProfileId())) {
            throw new IllegalStateException("Product does not belong to this seller.");
        }
    }

}
