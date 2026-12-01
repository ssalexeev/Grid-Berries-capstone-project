package org.capstone.promotionsservice.repository;

import jakarta.persistence.LockModeType;
import org.capstone.promotionsservice.domain.enums.RedemptionStatus;
import org.capstone.promotionsservice.domain.PromotionRedemption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PromotionRedemptionRepository extends JpaRepository<PromotionRedemption, Long> {

    Optional<PromotionRedemption> findByIdempotencyKey(String idempotencyKey);

    Optional<PromotionRedemption> findByOrderIdAndPromotion_Id(Long orderId, Long promotionId);

    long countByPromotion_IdAndStatusIn(Long promotionId, Collection<RedemptionStatus> statuses);

    long countByPromotion_IdAndUserIdAndStatusIn(
            Long promotionId,
            Long userId,
            Collection<RedemptionStatus> statuses
    );

    List<PromotionRedemption> findAllByOrderId(Long orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from PromotionRedemption r where r.orderId = :orderId order by r.id")
    List<PromotionRedemption> findAllByOrderIdForUpdate(@Param("orderId") Long orderId);
}
