package org.capstone.apigateway.dto;

import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.web.server.ServerWebExchange;

import java.time.Instant;

public record FallbackPayload(
        String service,
        String message,
        String reason,
        Instant timestamp
) {
    public static FallbackPayload buildFallbackPayload(ServerWebExchange exchange,
                                                        String serviceName,
                                                        String defaultMessage){

        Throwable exception = exchange.getAttribute(ServerWebExchangeUtils.CIRCUITBREAKER_EXECUTION_EXCEPTION_ATTR);
        String reason = exception != null ? exception.getClass().getSimpleName() : "UNAVAILABLE";

        return new FallbackPayload(
                serviceName,
                defaultMessage,
                reason,
                Instant.now()
        );
    }
}
