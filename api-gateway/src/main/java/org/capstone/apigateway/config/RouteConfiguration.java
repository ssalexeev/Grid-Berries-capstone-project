package org.capstone.apigateway.config;


import org.springframework.cloud.gateway.filter.factory.RetryGatewayFilterFactory;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import java.time.Duration;

@Configuration
public class RouteConfiguration {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {

        RetryGatewayFilterFactory.BackoffConfig backoff = new RetryGatewayFilterFactory.BackoffConfig();
        backoff.setFirstBackoff(Duration.ofMillis(100));
        backoff.setMaxBackoff(Duration.ofMillis(500));
        backoff.setFactor(2);

        return builder.routes()
                .route("shopping-service", p -> p
                        .path("/gridberries/shop/**")
                        .filters(f -> f
                                .stripPrefix(2)
                                .retry(retryConfig -> retryConfig
                                        .setRetries(2)
                                        .setMethods(HttpMethod.GET)
                                        .setStatuses(
                                                HttpStatus.BAD_GATEWAY,
                                                HttpStatus.SERVICE_UNAVAILABLE,
                                                HttpStatus.GATEWAY_TIMEOUT
                                        )
                                        .setBackoff(
                                                Duration.ofMillis(100),
                                                Duration.ofMillis(500),
                                                2
                                        ))

                                .circuitBreaker(config -> config
                                        .setName("shopsCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/shops")))
                        .uri("lb://shopping-service"))


                .route("catalog-service", p -> p
                        .path("/gridberries/catalog/**")
                        .filters(f -> f
                                .stripPrefix(2)
                                .retry(retryConfig -> retryConfig
                                        .setRetries(2)
                                        .setMethods(HttpMethod.GET)
                                        .setStatuses(
                                                HttpStatus.BAD_GATEWAY,
                                                HttpStatus.SERVICE_UNAVAILABLE,
                                                HttpStatus.GATEWAY_TIMEOUT
                                        )
                                        .setBackoff(
                                                Duration.ofMillis(100),
                                                Duration.ofMillis(500),
                                                2
                                        ))
                                .circuitBreaker(config -> config
                                        .setName("catalogsCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/catalogs")))
                        .uri("lb://catalog-service"))
                .build();
    }
}
