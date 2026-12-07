package org.capstone.apigateway.config;


import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfiguration {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("shopping-service", p -> p
                        .path("/gridberries/shop/**")
                        .filters(f -> f
                                .stripPrefix(2)
                                .circuitBreaker(config -> config
                                        .setName("shopsCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/shops")))
                        .uri("lb://shopping-service"))
                .route("catalog-service",p -> p
                        .path("/gridberries/catalog/**")
                        .filters(f -> f
                                .stripPrefix(2)
                                .circuitBreaker(config -> config
                                        .setName("catalogsCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/catalogs")))
                        .uri("lb://catalog-service"))
                .build();
    }
}
