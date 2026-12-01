package org.capstone.promotionsservice.repository;

import org.capstone.promotionsservice.domain.PromotionRedemption;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionRedemptionRepository extends JpaRepository<PromotionRedemption, Long> {
}
