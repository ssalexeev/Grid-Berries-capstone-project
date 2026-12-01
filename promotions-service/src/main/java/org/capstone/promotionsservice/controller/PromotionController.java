package org.capstone.promotionsservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.capstone.promotionsservice.dto.PromotionRedemptionResponse;
import org.capstone.promotionsservice.dto.PromotionRequest;
import org.capstone.promotionsservice.dto.PromotionResponse;
import org.capstone.promotionsservice.dto.ReservePromotionRequest;
import org.capstone.promotionsservice.service.PromotionRedemptionService;
import org.capstone.promotionsservice.service.PromotionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/promotions")
@RequiredArgsConstructor
public class PromotionController {
    private final PromotionService promotionService;
    private final PromotionRedemptionService promotionRedemptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PromotionResponse create(@Valid @RequestBody PromotionRequest request) {
        return promotionService.create(request);
    }

    @GetMapping
    public List<PromotionResponse> findAll(@RequestParam(required = false) Long targetId) {
        return promotionService.findAll(targetId);
    }

    @GetMapping("/{id}")
    public PromotionResponse findById(@PathVariable Long id) {
        return promotionService.findById(id);
    }

    @PutMapping("/{id}")
    public PromotionResponse update(@PathVariable Long id, @Valid @RequestBody PromotionRequest request) {
        return promotionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        promotionService.delete(id);
    }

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
