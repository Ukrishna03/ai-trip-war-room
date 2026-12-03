package com.tripwarroom.analytics.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tripwarroom.analytics.dto.MemberContributionResponse;
import com.tripwarroom.analytics.dto.TripAnalyticsResponse;
import com.tripwarroom.analytics.service.TripAnalyticsService;
import com.tripwarroom.repository.UserRepository;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/trips/rooms/{roomId}/analytics")
public class TripAnalyticsController {

    private final TripAnalyticsService analyticsService;
    private final UserRepository userRepository;

    public TripAnalyticsController(
            TripAnalyticsService analyticsService,
            UserRepository userRepository) {

        this.analyticsService = analyticsService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public Mono<TripAnalyticsResponse> getRoomOverview(
            @PathVariable Long roomId,
            @AuthenticationPrincipal Jwt jwt) {

        return userRepository.findByEmail(jwt.getSubject())
                .switchIfEmpty(Mono.error(
                        new IllegalStateException(
                                "Authenticated user not found"
                        )
                ))
                .flatMap(user ->
                        analyticsService.getRoomOverview(
                                roomId, user.getId()
                        )
                );
    }

    @GetMapping("/members")
    public Mono<List<MemberContributionResponse>> getMemberContributions(
            @PathVariable Long roomId,
            @AuthenticationPrincipal Jwt jwt) {

        return userRepository.findByEmail(jwt.getSubject())
                .switchIfEmpty(Mono.error(
                        new IllegalStateException(
                                "Authenticated user not found"
                        )
                ))
                .flatMap(user ->
                        analyticsService.getMemberContributions(
                                roomId, user.getId()
                        ).collectList()
                );
    }
}
