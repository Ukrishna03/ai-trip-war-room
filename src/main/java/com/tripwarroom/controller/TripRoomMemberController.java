package com.tripwarroom.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.tripwarroom.dto.TripInvitationRequest;
import com.tripwarroom.entity.TripInvitation;
import com.tripwarroom.entity.TripRoomMember;
import com.tripwarroom.repository.UserRepository;
import com.tripwarroom.service.TripRoomMemberService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/trips")
public class TripRoomMemberController {

    @Autowired
    private TripRoomMemberService memberService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/rooms/{roomId}/invitations")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<TripInvitation> sendInvitation(
            @PathVariable Long roomId,
            @Valid @RequestBody TripInvitationRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        return getUserId(jwt)
                .flatMap(userId -> memberService.sendInvitation(
                        roomId, userId, request));
    }

    @PostMapping("/invitations/{invitationId}/accept")
    public Mono<TripRoomMember> acceptInvitation(
            @PathVariable Long invitationId,
            @AuthenticationPrincipal Jwt jwt) {

        return memberService.acceptInvitation(
                invitationId, jwt.getSubject());
    }

    @GetMapping("/rooms/{roomId}/members")
    public Flux<TripRoomMember> getRoomMembers(
            @PathVariable Long roomId,
            @AuthenticationPrincipal Jwt jwt) {

        return getUserId(jwt)
                .flatMapMany(userId ->
                        memberService.getRoomMembers(roomId, userId));
    }

    @PutMapping("/rooms/{roomId}/members/{memberUserId}/role")
    public Mono<TripRoomMember> updateMemberRole(
            @PathVariable Long roomId,
            @PathVariable Long memberUserId,
            @RequestParam String role,
            @AuthenticationPrincipal Jwt jwt) {

        return getUserId(jwt)
                .flatMap(leaderId ->
                        memberService.updateMemberRole(
                                roomId, leaderId, memberUserId, role));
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
