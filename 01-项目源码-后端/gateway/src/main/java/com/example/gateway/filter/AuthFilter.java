package com.example.gateway.filter;

import com.example.common.util.JwtUtil;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

@Component
public class AuthFilter extends AbstractGatewayFilterFactory<AuthFilter.Config> {

    private static final List<String> WHITE_LIST = Arrays.asList(
            "/api/user/login",
            "/api/user/register",
            "/api/user/check-username"
    );

    public AuthFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getPath().value();

            if (WHITE_LIST.contains(path)) {
                return chain.filter(exchange);
            }

            if (path.startsWith("/api/user/") ||
                path.startsWith("/api/hospital/") ||
                path.startsWith("/api/schedule/") ||
                path.startsWith("/api/registration/")) {

                String token = request.getHeaders().getFirst("Authorization");
                if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
                    token = token.substring(7);
                    if (JwtUtil.verifyToken(token)) {
                        Long userId = JwtUtil.getUserId(token);
                        if (userId != null) {
                            ServerHttpRequest modifiedRequest = request.mutate()
                                    .header("X-User-Id", String.valueOf(userId))
                                    .build();
                            return chain.filter(exchange.mutate().request(modifiedRequest).build());
                        }
                    }
                }
            }

            return chain.filter(exchange);
        };
    }

    public static class Config {
    }
}