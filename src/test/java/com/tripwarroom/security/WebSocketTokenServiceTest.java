package com.tripwarroom.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebSocketTokenServiceTest {

    @Mock
    private ReactiveJwtDecoder jwtDecoder;

    @InjectMocks
    private WebSocketTokenService tokenService;

    @Test
    void shouldValidateToken() {

        Jwt jwt = Jwt.withTokenValue("valid-token")
                .header("alg", "HS256")
                .claim("sub", "tester@example.com")
                .build();

        when(jwtDecoder.decode("valid-token"))
                .thenReturn(Mono.just(jwt));

        StepVerifier.create(tokenService.validateToken("valid-token"))
                .expectNext(jwt)
                .verifyComplete();

        verify(jwtDecoder).decode("valid-token");
    }

    @Test
    void shouldRejectEmptyToken() {

        StepVerifier.create(tokenService.validateToken(""))
                .expectError(IllegalArgumentException.class)
                .verify();

        verifyNoInteractions(jwtDecoder);
    }
}
