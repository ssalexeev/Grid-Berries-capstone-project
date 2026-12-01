package org.capstone.promotionsservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.capstone.promotionsservice.dto.PromotionRedemptionResponse;
import org.capstone.promotionsservice.dto.ReservePromotionRequest;
import org.capstone.promotionsservice.service.PromotionRedemptionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/promotions")
@RequiredArgsConstructor
public class PromotionRedemptionController {
    private final PromotionRedemptionService promotionRedemptionService;


    @PostMapping("/reserve")
    @ResponseStatus(HttpStatus.CREATED)
    public PromotionRedemptionResponse reserve(@Valid @RequestBody ReservePromotionRequest request) {
        return promotionRedemptionService.reserve(request);
    }

    @PostMapping("/confirm/{orderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirm(@PathVariable Long orderId) {
        promotionRedemptionService.confirmOrder(orderId);
    }

    @PostMapping("/release/{orderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void release(@PathVariable Long orderId) {
        promotionRedemptionService.releaseOrder(orderId);
    }
}
