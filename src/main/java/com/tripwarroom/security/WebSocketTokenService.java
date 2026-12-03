package com.tripwarroom.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;

@Service
public class WebSocketTokenService {

    private final ReactiveJwtDecoder jwtDecoder;

    public WebSocketTokenService(
            ReactiveJwtDecoder jwtDecoder) {

        this.jwtDecoder = jwtDecoder;
    }

    public Mono<Jwt> validateToken(String token) {

        if (token == null || token.isBlank()) {
            return Mono.error(
                    new IllegalArgumentException(
                            "WebSocket authentication token is required"
                    )
            );
        }

        return jwtDecoder.decode(token);
    }
}
