package com.tripwarroom.ai.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tripwarroom.ai.dto.RecommendationRequest;
import com.tripwarroom.ai.dto.RecommendationResponse;
import com.tripwarroom.ai.service.RecommendationService;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/ai/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(
            RecommendationService recommendationService) {

        this.recommendationService = recommendationService;
    }

    @PostMapping
    public Mono<ResponseEntity<RecommendationResponse>> recommend(
            @Valid @RequestBody RecommendationRequest request) {

        return recommendationService.recommend(request)
                .map(ResponseEntity::ok);
    }
}
