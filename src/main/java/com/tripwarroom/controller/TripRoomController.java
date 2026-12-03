package com.tripwarroom.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.tripwarroom.dto.CreateTripRoomRequest;
import com.tripwarroom.dto.UpdateTripRoomRequest;
import com.tripwarroom.entity.TripRoom;
import com.tripwarroom.entity.User;
import com.tripwarroom.repository.UserRepository;
import com.tripwarroom.service.TripRoomService;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/trips")
public class TripRoomController {

    @Autowired
    private TripRoomService tripRoomService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/rooms")
    public Mono<ResponseEntity<TripRoom>> createTripRoom(
            @Valid @RequestBody CreateTripRoomRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        return getUserId(jwt)
                .flatMap(userId ->
                        tripRoomService.createTripRoom(request, userId))
                .map(room ->
                        ResponseEntity.status(HttpStatus.CREATED).body(room));
    }

    @GetMapping("/rooms")
    public Mono<ResponseEntity<List<TripRoom>>> getMyTripRooms(
            @AuthenticationPrincipal Jwt jwt) {

        return getUserId(jwt)
                .flatMap(userId ->
                        tripRoomService.getMyTripRooms(userId).collectList())
                .map(ResponseEntity::ok);
    }

    @GetMapping("/rooms/{roomId}")
    public Mono<ResponseEntity<TripRoom>> getTripRoomById(
            @PathVariable Long roomId,
            @AuthenticationPrincipal Jwt jwt) {

        return getUserId(jwt)
                .flatMap(userId ->
                        tripRoomService.getTripRoomById(roomId, userId))
                .map(ResponseEntity::ok);
    }

    @PutMapping("/rooms/{roomId}")
    public Mono<ResponseEntity<TripRoom>> updateTripRoom(
            @PathVariable Long roomId,
            @Valid @RequestBody UpdateTripRoomRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        return getUserId(jwt)
                .flatMap(userId ->
                        tripRoomService.updateTripRoom(roomId, userId, request))
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/rooms/{roomId}")
    public Mono<ResponseEntity<Void>> deleteTripRoom(
            @PathVariable Long roomId,
            @AuthenticationPrincipal Jwt jwt) {

        return getUserId(jwt)
                .flatMap(userId ->
                        tripRoomService.deleteTripRoom(roomId, userId))
                .thenReturn(ResponseEntity.noContent().<Void>build());
    }

    private Mono<Long> getUserId(Jwt jwt) {
        return userRepository.findByEmail(jwt.getSubject())
                .map(User::getId);
    }
}
