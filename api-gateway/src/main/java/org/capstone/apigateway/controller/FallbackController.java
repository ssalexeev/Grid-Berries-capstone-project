package org.capstone.apigateway.controller;

import org.capstone.apigateway.dto.FallbackPayload;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @RequestMapping(
            value = "/shops",
            method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.PATCH}
    )
    public Mono<ResponseEntity<FallbackPayload>> shopsFallback(ServerWebExchange exchange) {
        FallbackPayload fallbackPayload = FallbackPayload.buildFallbackPayload(
                exchange,
                "shopping-service",
                "Shopping service is temporarily unavailable. Please try again shortly."
        );
        return Mono.just(
                ResponseEntity
                        .status(HttpStatus.SERVICE_UNAVAILABLE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(fallbackPayload));
    }

    @RequestMapping(
            value = "/catalog",
            method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.PATCH}
    )
    public Mono<ResponseEntity<FallbackPayload>> catalogFallback(ServerWebExchange exchange) {
        FallbackPayload fallbackPayload = FallbackPayload.buildFallbackPayload(
                exchange,
                "catalog-service",
                "Catalog service is temporarily unavailable. Please try again shortly."
        );

        return Mono.just(
                ResponseEntity
                        .status(HttpStatus.SERVICE_UNAVAILABLE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(fallbackPayload));
    }
}
