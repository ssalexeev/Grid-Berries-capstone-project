package org.capstone.promotionsservice.service;

import lombok.RequiredArgsConstructor;
import org.capstone.promotionsservice.dto.PromotionRequest;
import org.capstone.promotionsservice.dto.PromotionResponse;
import org.capstone.promotionsservice.domain.Promotion;
import org.capstone.promotionsservice.domain.enums.PromotionScope;
import org.capstone.promotionsservice.domain.enums.DiscountType;
import org.capstone.promotionsservice.repository.PromotionRepository;
import org.capstone.promotionsservice.util.PromotionNotFoundException;
import org.capstone.promotionsservice.util.mapper.PromotionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class PromotionService {
    private final PromotionRepository promotionRepository;
    private final PromotionMapper promotionMapper;

    public PromotionResponse create(PromotionRequest request) {
        validate(request);
        Promotion promotion = promotionMapper.toEntity(request);
        return promotionMapper.toResponse(promotionRepository.save(promotion));
    }

    @Transactional(readOnly = true)
    public List<PromotionResponse> findAll(Long targetId) {
        List<Promotion> promotions = targetId == null
                ? promotionRepository.findAll()
                : promotionRepository.findAllByTargetId(targetId);
        return promotions.stream().map(promotionMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PromotionResponse findById(Long id) {
        return promotionMapper.toResponse(getPromotion(id));
    }

    public PromotionResponse update(Long id, PromotionRequest request) {
        validate(request);
        promotionExistsById(id);

        Promotion promotion = promotionMapper.toEntity(request);
        promotion.setId(id);

        return promotionMapper.toResponse(promotionRepository.save(promotion));
    }

    public void delete(Long id) {
        promotionRepository.delete(getPromotion(id));
    }

    private void promotionExistsById(Long id){
       if(!promotionRepository.existsById(id)){
           throw new PromotionNotFoundException(id);
       }
    }
    private Promotion getPromotion(Long id) {
        return promotionRepository.findById(id).orElseThrow(() -> new PromotionNotFoundException(id));
    }

    private void validate(PromotionRequest request) {
        if (!request.endsAt().isAfter(request.startsAt())) {
            throw new IllegalArgumentException("endsAt must be after startsAt");
        }
        if (request.scope() == PromotionScope.PLATFORM && request.targetId() != null
                || request.scope() != PromotionScope.PLATFORM && request.targetId() == null) {
            throw new IllegalArgumentException("targetId must be null only for PLATFORM promotions");
        }
        if (request.discountType() == DiscountType.PERCENTAGE
                && (request.discountValue().compareTo(BigDecimal.ZERO) <= 0
                || request.discountValue().compareTo(BigDecimal.valueOf(100)) > 0)) {
            throw new IllegalArgumentException("Percentage discount must be greater than 0 and at most 100");
        }
    }

}
