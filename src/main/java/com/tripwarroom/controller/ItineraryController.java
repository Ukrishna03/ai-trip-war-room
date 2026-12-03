package com.tripwarroom.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.tripwarroom.dto.CreateActivityRequest;
import com.tripwarroom.dto.UpdateActivityRequest;
import com.tripwarroom.entity.ItineraryActivity;
import com.tripwarroom.repository.UserRepository;
import com.tripwarroom.service.ItineraryService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/trips/rooms/{roomId}/activities")
public class ItineraryController {

    @Autowired
    private ItineraryService itineraryService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ItineraryActivity> createActivity(
            @PathVariable Long roomId,
            @Valid @RequestBody CreateActivityRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        return getUserId(jwt)
                .flatMap(userId ->
                        itineraryService.createActivity(
                                roomId, userId, request));
    }

    @GetMapping
    public Flux<ItineraryActivity> getActivities(
            @PathVariable Long roomId,
            @AuthenticationPrincipal Jwt jwt) {

        return getUserId(jwt)
                .flatMapMany(userId ->
                        itineraryService.getActivities(roomId, userId));
    }

    @PutMapping("/{activityId}")
    public Mono<ItineraryActivity> updateActivity(
            @PathVariable Long roomId,
            @PathVariable Long activityId,
            @Valid @RequestBody UpdateActivityRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        return getUserId(jwt)
                .flatMap(userId ->
                        itineraryService.updateActivity(
                                roomId, activityId, userId, request));
    }

    @DeleteMapping("/{activityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteActivity(
            @PathVariable Long roomId,
            @PathVariable Long activityId,
            @AuthenticationPrincipal Jwt jwt) {

        return getUserId(jwt)
                .flatMap(userId ->
                        itineraryService.deleteActivity(
                                roomId, activityId, userId));
    }

    private Mono<Long> getUserId(Jwt jwt) {

        return userRepository.findByEmail(jwt.getSubject())
                .map(user -> user.getId())
                .switchIfEmpty(Mono.error(
                        new org.springframework.web.server.ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Authenticated user not found")));
    }
}
