package org.capstone.promotionsservice.repository;

import org.capstone.promotionsservice.domain.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {
    List<Promotion> findAllByTargetId(Long targetId);
}
