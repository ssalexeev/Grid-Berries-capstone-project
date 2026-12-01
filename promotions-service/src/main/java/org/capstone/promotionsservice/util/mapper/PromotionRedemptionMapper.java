package org.capstone.promotionsservice.util.mapper;


import org.capstone.promotionsservice.domain.Promotion;
import org.capstone.promotionsservice.domain.PromotionRedemption;
import org.capstone.promotionsservice.dto.PromotionRedemptionResponse;
import org.mapstruct.Mapper;

@Mapper(implementationName = "spring")
public interface PromotionRedemptionMapper {

    PromotionRedemptionResponse toResponse(PromotionRedemption promotion);

}
