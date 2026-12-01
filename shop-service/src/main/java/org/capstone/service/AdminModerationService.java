package org.capstone.service;

import lombok.RequiredArgsConstructor;
import org.capstone.domain.User;
import org.capstone.domain.enums.Role;
import org.capstone.repository.jpa.SellerProfileRepository;
import org.capstone.repository.jpa.UserRepository;
import client.CatalogClient;
import client.CatalogProductModerationRequest;
import client.CatalogProductResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminModerationService {
    private final UserRepository userRepository;
    private final SellerProfileRepository sellerProfileRepository;
    private final CatalogClient catalogClient;

    @Transactional
    public User suspendSeller(Long userId) {
        User user = getSeller(userId);
        user.setIsActive(false);
        User suspendedUser = userRepository.save(user);
        sellerProfileRepository.findByUserId(userId)
                .ifPresent(profile -> catalogClient.suspendSellerProducts(profile.getId()));
        return suspendedUser;
    }

    @Transactional
    public User reinstateSeller(Long userId) {
        User user = getSeller(userId);
        user.setIsActive(true);
        return userRepository.save(user);
    }

    public CatalogProductResponse approveProduct(Long productId) {
        return catalogClient.moderateProduct(productId, new CatalogProductModerationRequest("ACTIVE"));
    }

    public CatalogProductResponse suspendProduct(Long productId) {
        return catalogClient.moderateProduct(productId, new CatalogProductModerationRequest("SUSPENDED"));
    }

    private User getSeller(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        if (user.getRole() != Role.SELLER) {
            throw new IllegalStateException("Only seller accounts can be moderated.");
        }
        return user;
    }
}
