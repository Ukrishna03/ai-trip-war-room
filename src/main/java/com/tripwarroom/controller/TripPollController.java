package com.tripwarroom.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.tripwarroom.dto.CastVoteRequest;
import com.tripwarroom.dto.CreatePollRequest;
import com.tripwarroom.entity.TripPoll;
import com.tripwarroom.entity.TripPollVote;
import com.tripwarroom.repository.UserRepository;
import com.tripwarroom.service.TripPollService;
import com.tripwarroom.service.TripPollService.PollResult;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/trips/rooms/{roomId}/polls")
@Validated
public class TripPollController {

    private final TripPollService pollService;
    private final UserRepository userRepository;

    public TripPollController(
            TripPollService pollService,
            UserRepository userRepository) {

        this.pollService = pollService;
        this.userRepository = userRepository;
    }

    // Create a poll
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<TripPoll> createPoll(
            @PathVariable Long roomId,
            @Valid @RequestBody CreatePollRequest request,
            JwtAuthenticationToken authentication) {

        return getUserId(authentication)
                .flatMap(userId ->
                        pollService.createPoll(roomId, userId, request));
    }

    // Get all polls in a room
    @GetMapping
    public Flux<TripPoll> getRoomPolls(
            @PathVariable Long roomId,
            JwtAuthenticationToken authentication) {

        return getUserId(authentication)
                .flatMapMany(userId ->
                        pollService.getRoomPolls(roomId, userId));
    }

    // Get one poll
    @GetMapping("/{pollId}")
    public Mono<TripPoll> getPoll(
            @PathVariable Long roomId,
            @PathVariable Long pollId,
            JwtAuthenticationToken authentication) {

        return getUserId(authentication)
                .flatMap(userId ->
                        pollService.getPoll(roomId, pollId, userId));
    }

    // Cast a vote
    @PostMapping("/{pollId}/votes")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<TripPollVote> castVote(
            @PathVariable Long roomId,
            @PathVariable Long pollId,
            @Valid @RequestBody CastVoteRequest request,
            JwtAuthenticationToken authentication) {

        return getUserId(authentication)
                .flatMap(userId ->
                        pollService.castVote(
                                roomId,
                                pollId,
                                userId,
                                request.getOptionId()));
    }

    // Get poll results
    @GetMapping("/{pollId}/results")
    public Mono<List<PollResult>> getPollResults(
            @PathVariable Long roomId,
            @PathVariable Long pollId,
            JwtAuthenticationToken authentication) {

        return getUserId(authentication)
                .flatMap(userId ->
                        pollService.getPollResults(
                                roomId, pollId, userId));
    }

    // Close a poll
    @PutMapping("/{pollId}/close")
    public Mono<TripPoll> closePoll(
            @PathVariable Long roomId,
            @PathVariable Long pollId,
            JwtAuthenticationToken authentication) {

        return getUserId(authentication)
                .flatMap(userId ->
                        pollService.closePoll(
                                roomId, pollId, userId));
    }

    // Resolve authenticated user
    private Mono<Long> getUserId(
            JwtAuthenticationToken authentication) {

        return userRepository.findByEmail(
                        authentication.getToken().getSubject())
                .switchIfEmpty(Mono.error(
                        new org.springframework.web.server.ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Authenticated user not found")))
                .map(user -> user.getId());
    }
}
