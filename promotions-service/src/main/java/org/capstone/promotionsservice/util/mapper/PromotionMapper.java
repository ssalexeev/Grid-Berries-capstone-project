package org.capstone.promotionsservice.util.mapper;

import org.capstone.promotionsservice.domain.Promotion;
import org.capstone.promotionsservice.dto.PromotionRequest;
import org.capstone.promotionsservice.dto.PromotionResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(implementationName = "spring")
public interface PromotionMapper {

    @Mapping(target = "id", ignore = true)
    Promotion toEntity(PromotionRequest promotionRequest);

    PromotionResponse toResponse(Promotion promotion);

}
