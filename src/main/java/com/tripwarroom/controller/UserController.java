package com.tripwarroom.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.tripwarroom.dto.ApiResponse;
import com.tripwarroom.dto.LoginRequest;
import com.tripwarroom.dto.RegisterRequest;
import com.tripwarroom.service.JwtService;
import com.tripwarroom.service.UserService;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/register")
    public Mono<ResponseEntity<ApiResponse>> registerUser(
            @Valid @RequestBody RegisterRequest request) {

        return userService.registerUser(request)
                .map(user -> {
                    user.setPassword(null);

                    ApiResponse response = new ApiResponse(
                            "User registered successfully", user);

                    return ResponseEntity.status(HttpStatus.CREATED).body(response);
                });
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<ApiResponse>> loginUser(
            @Valid @RequestBody LoginRequest request) {

        return userService.loginUser(request)
                .map(user -> {

                    String token = jwtService.generateToken(user);

                    Map<String, Object> loginData = Map.of(
                            "token", token,
                            "tokenType", "Bearer",
                            "expiresIn", 3600
                    );

                    ApiResponse response = new ApiResponse(
                            "Login successful", loginData);

                    return ResponseEntity.ok(response);
                });
    }

    @GetMapping("/profile")
    public Mono<Map<String, String>> getProfile(
            @AuthenticationPrincipal Jwt jwt) {

        return Mono.just(Map.of(
                "email", jwt.getSubject()
        ));
    }
}
