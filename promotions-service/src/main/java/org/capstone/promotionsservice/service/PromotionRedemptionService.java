package org.capstone.promotionsservice.service;

import lombok.RequiredArgsConstructor;
import org.capstone.promotionsservice.domain.Promotion;
import org.capstone.promotionsservice.domain.PromotionRedemption;
import org.capstone.promotionsservice.domain.enums.PromotionStatus;
import org.capstone.promotionsservice.domain.enums.RedemptionStatus;
import org.capstone.promotionsservice.dto.PromotionRedemptionResponse;
import org.capstone.promotionsservice.dto.ReservePromotionRequest;
import org.capstone.promotionsservice.repository.PromotionRedemptionRepository;
import org.capstone.promotionsservice.repository.PromotionRepository;
import org.capstone.promotionsservice.util.PromotionNotFoundException;
import org.capstone.promotionsservice.util.PromotionRedemptionNotFoundException;
import org.capstone.promotionsservice.util.RedemptionConflictException;
import org.capstone.promotionsservice.util.mapper.PromotionRedemptionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class PromotionRedemptionService {

    private static final List<RedemptionStatus> USAGE_COUNTED_STATUSES =
            List.of(
                    RedemptionStatus.RESERVED,
                    RedemptionStatus.CONFIRMED
            );

    private final PromotionRedemptionMapper promotionRedemptionMapper;
    private final PromotionRepository promotionRepository;
    private final PromotionRedemptionRepository redemptionRepository;

    public PromotionRedemptionResponse reserve(ReservePromotionRequest request) {
        Optional<PromotionRedemption> byIdempotencyKey =
                redemptionRepository.findByIdempotencyKey(request.idempotencyKey());
        if (byIdempotencyKey.isPresent()) {
            return resolveIdempotentRetry(byIdempotencyKey.get(), request);
        }

        Promotion promotion = promotionRepository.findByIdForUpdate(request.promotionId())
                .orElseThrow(() -> new PromotionNotFoundException(request.promotionId()));

        byIdempotencyKey = redemptionRepository.findByIdempotencyKey(request.idempotencyKey());
        if (byIdempotencyKey.isPresent()) {
            return resolveIdempotentRetry(byIdempotencyKey.get(), request);
        }

        Optional<PromotionRedemption> forOrder =
                redemptionRepository.findByOrderIdAndPromotion_Id(request.orderId(), request.promotionId());
        if (forOrder.isPresent()) {
            return resolveIdempotentRetry(forOrder.get(), request);
        }

        validatePromotion(promotion);
        validateUsageLimits(promotion, request.userId());

        PromotionRedemption redemption = new PromotionRedemption();
        redemption.setPromotion(promotion);
        redemption.setUserId(request.userId());
        redemption.setOrderId(request.orderId());
        redemption.setIdempotencyKey(request.idempotencyKey());
        redemption.setDiscountAmount(request.discountAmount());
        redemption.setStatus(RedemptionStatus.RESERVED);

        return promotionRedemptionMapper.toResponse(redemptionRepository.save(redemption));
    }

    public void confirmOrder(Long orderId) {
        List<PromotionRedemption> redemptions = lockRedemptionsForOrder(orderId);
        for (PromotionRedemption redemption : redemptions) {
            if (redemption.getStatus() == RedemptionStatus.RELEASED) {
                throw new RedemptionConflictException("A released promotion redemption cannot be confirmed");
            }
            redemption.setStatus(RedemptionStatus.CONFIRMED);
        }
    }

    public void releaseOrder(Long orderId) {
        List<PromotionRedemption> redemptions = lockRedemptionsForOrder(orderId);
        for (PromotionRedemption redemption : redemptions) {
            redemption.setStatus(RedemptionStatus.RELEASED);
        }
    }

    private List<PromotionRedemption> lockRedemptionsForOrder(Long orderId) {
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("orderId must be positive");
        }

        List<PromotionRedemption> observedRedemptions = redemptionRepository.findAllByOrderId(orderId);
        if (observedRedemptions.isEmpty()) {
            throw new PromotionRedemptionNotFoundException(orderId);
        }

        observedRedemptions.stream()
                .map(redemption -> redemption.getPromotion().getId())
                .distinct()
                .sorted(Comparator.naturalOrder())
                .forEach(promotionId -> promotionRepository.findByIdForUpdate(promotionId)
                        .orElseThrow(() -> new PromotionNotFoundException(promotionId)));

        return redemptionRepository.findAllByOrderIdForUpdate(orderId);
    }

    private void validatePromotion(Promotion promotion) {
        LocalDateTime now = LocalDateTime.now();
        if (promotion.getStatus() != PromotionStatus.ACTIVE
                || now.isBefore(promotion.getStartsAt())
                || now.isAfter(promotion.getEndsAt())) {
            throw new RedemptionConflictException("Promotion is not currently active");
        }
    }

    private void validateUsageLimits(Promotion promotion, Long userId) {
        long totalUses = redemptionRepository.countByPromotion_IdAndStatusIn(
                promotion.getId(),
                USAGE_COUNTED_STATUSES
        );
        if (promotion.getMaxTotalRedemptions() != null
                && totalUses >= promotion.getMaxTotalRedemptions()) {
            throw new RedemptionConflictException("Promotion redemption limit has been reached");
        }

        long userUses = redemptionRepository.countByPromotion_IdAndUserIdAndStatusIn(
                promotion.getId(),
                userId,
                USAGE_COUNTED_STATUSES
        );
        if (promotion.getMaxUsesPerUser() != null && userUses >= promotion.getMaxUsesPerUser()) {
            throw new RedemptionConflictException("User promotion redemption limit has been reached");
        }
    }

    private PromotionRedemptionResponse resolveIdempotentRetry(
            PromotionRedemption redemption,
            ReservePromotionRequest request
    ) {
        boolean sameRequest = redemption.getPromotion().getId().equals(request.promotionId())
                && redemption.getUserId().equals(request.userId())
                && redemption.getOrderId().equals(request.orderId())
                && redemption.getDiscountAmount().compareTo(request.discountAmount()) == 0;
        if (!sameRequest) {
            throw new RedemptionConflictException(
                    "Idempotency key or order is already associated with a different redemption"
            );
        }
        return promotionRedemptionMapper.toResponse(redemption);
    }

}
