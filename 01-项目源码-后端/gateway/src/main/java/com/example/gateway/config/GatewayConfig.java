package com.example.gateway.config;

import com.example.gateway.filter.AuthFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder, AuthFilter authFilter) {
        return builder.routes()
                .route("user-service", r -> r.path("/api/user/**")
                        .filters(f -> f.stripPrefix(2).filter(authFilter.apply(new AuthFilter.Config())))
                        .uri("http://localhost:8081"))
                .route("hospital-service", r -> r.path("/api/hospital/**")
                        .filters(f -> f.stripPrefix(2).filter(authFilter.apply(new AuthFilter.Config())))
                        .uri("http://localhost:8082"))
                .route("schedule-service", r -> r.path("/api/schedule/**")
                        .filters(f -> f.stripPrefix(2).filter(authFilter.apply(new AuthFilter.Config())))
                        .uri("http://localhost:8083"))
                .route("registration-service", r -> r.path("/api/registration/**")
                        .filters(f -> f.stripPrefix(2).filter(authFilter.apply(new AuthFilter.Config())))
                        .uri("http://localhost:8084"))
                .build();
    }
}