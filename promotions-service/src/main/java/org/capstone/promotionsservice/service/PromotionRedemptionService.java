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

/**
 * Manages the two-phase lifecycle of promotion redemptions ({@code RESERVED -> CONFIRMED / RELEASED}).
 * <p>
 * Guarantees quota consistency and prevents race conditions or deadlocks across concurrent requests
 * by enforcing a strict pessimistic lock acquisition order: parent {@link Promotion} rows (ordered by ID)
 * are always locked before child {@link PromotionRedemption} rows.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class PromotionRedemptionService {

    /**
     * Redemption statuses that consume promotion usage quotas (both global and per-user).
     * {@link RedemptionStatus#RELEASED} redemptions are excluded so their quota returns to the pool.
     */
    private static final List<RedemptionStatus> USAGE_COUNTED_STATUSES =
            List.of(
                    RedemptionStatus.RESERVED,
                    RedemptionStatus.CONFIRMED
            );

    private final PromotionRedemptionMapper promotionRedemptionMapper;
    private final PromotionRepository promotionRepository;
    private final PromotionRedemptionRepository redemptionRepository;

    /**
     * Reserves a promotion for an order idempotently while enforcing promotion validity and usage limits.
     * <p>
     * Performs an optimistic idempotency check first, then acquires a pessimistic write lock on the target
     * {@link Promotion} to serialize concurrent quota checks, and re-verifies idempotency and order uniqueness
     * inside the lock before persisting a {@link RedemptionStatus#RESERVED} record.
     *
     * @param request the reservation details including promotion ID, order ID, user ID, discount, and idempotency key
     * @return the newly created or previously recorded {@link PromotionRedemptionResponse}
     * @throws PromotionNotFoundException  if the target promotion does not exist
     * @throws RedemptionConflictException if the idempotency key or {@code (orderId, promotionId)} pair is already
     *                                     bound to different parameters, if the promotion is inactive/outside its
     *                                     active window, or if global/per-user usage limits are exhausted
     */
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

    /**
     * Finalizes all promotion redemptions associated with the given order by transitioning them
     * to {@link RedemptionStatus#CONFIRMED}.
     * <p>
     * This operation is idempotent for already confirmed redemptions, but rejects confirmation
     * if any redemption for the order has already been released.
     *
     * @param orderId the identifier of the order whose redemptions should be confirmed (must be positive)
     * @throws IllegalArgumentException             if {@code orderId} is {@code null} or non-positive
     * @throws PromotionRedemptionNotFoundException if no redemptions exist for the given {@code orderId}
     * @throws PromotionNotFoundException           if an associated promotion no longer exists
     * @throws RedemptionConflictException          if any redemption for the order is in {@link RedemptionStatus#RELEASED} state
     */
    public void confirmOrder(Long orderId) {
        List<PromotionRedemption> redemptions = lockRedemptionsForOrder(orderId);
        for (PromotionRedemption redemption : redemptions) {
            if (redemption.getStatus() == RedemptionStatus.RELEASED) {
                throw new RedemptionConflictException("A released promotion redemption cannot be confirmed");
            }
            redemption.setStatus(RedemptionStatus.CONFIRMED);
        }
    }

    /**
     * Cancels all promotion redemptions associated with the given order by transitioning them
     * to {@link RedemptionStatus#RELEASED}, returning their quota to the available pool.
     * <p>
     * Calling this method multiple times for the same order is idempotent.
     *
     * @param orderId the identifier of the order whose redemptions should be released (must be positive)
     * @throws IllegalArgumentException             if {@code orderId} is {@code null} or non-positive
     * @throws PromotionRedemptionNotFoundException if no redemptions exist for the given {@code orderId}
     * @throws PromotionNotFoundException           if an associated promotion no longer exists
     */
    public void releaseOrder(Long orderId) {
        List<PromotionRedemption> redemptions = lockRedemptionsForOrder(orderId);
        for (PromotionRedemption redemption : redemptions) {
            redemption.setStatus(RedemptionStatus.RELEASED);
        }
    }

    /**
     * Acquires pessimistic write locks for all promotions and redemptions linked to an order in a
     * deterministic order to prevent database deadlocks.
     * <p>
     * Lock hierarchy: distinct parent {@link Promotion} rows sorted by ascending ID first, followed by
     * the {@link PromotionRedemption} rows for the order. This matches the lock order used in
     * {@link #reserve(ReservePromotionRequest)}.
     *
     * @param orderId the positive order identifier
     * @return the locked list of {@link PromotionRedemption} entities for the order
     * @throws IllegalArgumentException             if {@code orderId} is {@code null} or {@code <= 0}
     * @throws PromotionRedemptionNotFoundException if the order has no associated redemptions
     * @throws PromotionNotFoundException           if a referenced promotion cannot be found
     */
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

    /**
     * Verifies that the promotion has {@link PromotionStatus#ACTIVE} status and that the current
     * timestamp falls inclusively within {@code [startsAt, endsAt]}.
     *
     * @param promotion the promotion entity to validate
     * @throws RedemptionConflictException if the promotion is inactive, not yet started, or expired
     */
    private void validatePromotion(Promotion promotion) {
        LocalDateTime now = LocalDateTime.now();
        if (promotion.getStatus() != PromotionStatus.ACTIVE
                || now.isBefore(promotion.getStartsAt())
                || now.isAfter(promotion.getEndsAt())) {
            throw new RedemptionConflictException("Promotion is not currently active");
        }
    }

    /**
     * Checks global ({@code maxTotalRedemptions}) and per-user ({@code maxUsesPerUser}) usage quotas
     * counting redemptions in {@link #USAGE_COUNTED_STATUSES}. Must be invoked while holding a write lock
     * on the {@code promotion} row.
     *
     * @param promotion the locked promotion entity being redeemed
     * @param userId    the ID of the user attempting the redemption
     * @throws RedemptionConflictException if either the total or per-user redemption limit has been reached
     */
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

    /**
     * Validates an existing redemption found by idempotency key or {@code (orderId, promotionId)} against
     * the incoming request payload.
     *
     * @param redemption the existing persisted redemption
     * @param request    the incoming reservation request
     * @return the mapped {@link PromotionRedemptionResponse} if all business attributes match
     * @throws RedemptionConflictException if the existing record differs in promotion, user, order, or discount amount
     */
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