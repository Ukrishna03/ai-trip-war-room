package com.tripwarroom.service;

import java.time.LocalDateTime;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tripwarroom.dto.TripInvitationRequest;
import com.tripwarroom.entity.TripInvitation;
import com.tripwarroom.entity.TripRoomMember;
import com.tripwarroom.repository.TripInvitationRepository;
import com.tripwarroom.repository.TripRoomMemberRepository;
import com.tripwarroom.repository.TripRoomRepository;
import com.tripwarroom.repository.UserRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class TripRoomMemberService {

    @Autowired
    private TripRoomRepository tripRoomRepository;

    @Autowired
    private TripRoomMemberRepository memberRepository;

    @Autowired
    private TripInvitationRepository invitationRepository;

    @Autowired
    private UserRepository userRepository;

    public Mono<TripInvitation> sendInvitation(
            Long roomId, Long leaderId, TripInvitationRequest request) {

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String role = request.getRole().trim().toUpperCase(Locale.ROOT);

        return requireLeader(roomId, leaderId)
                .then(userRepository.findByEmail(email)
                        .switchIfEmpty(Mono.error(new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No registered user found with this email"))))
                .flatMap(invitedUser ->
                        memberRepository.findByRoomIdAndUserId(
                                roomId, invitedUser.getId())
                        .flatMap(existing -> Mono.<TripInvitation>error(
                                new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "User is already a room member")))
                        .switchIfEmpty(
                                invitationRepository
                                .findByRoomIdAndInvitedEmail(roomId, email)
                                .flatMap(existing -> Mono.<TripInvitation>error(
                                        new ResponseStatusException(
                                                HttpStatus.CONFLICT,
                                                "An invitation already exists")))
                                .switchIfEmpty(Mono.defer(() -> {
                                    TripInvitation invitation =
                                            new TripInvitation();

                                    invitation.setRoomId(roomId);
                                    invitation.setInvitedEmail(email);
                                    invitation.setInvitedBy(leaderId);
                                    invitation.setRole(role);
                                    invitation.setStatus("PENDING");
                                    invitation.setCreatedAt(
                                            LocalDateTime.now());

                                    return invitationRepository.save(invitation);
                                }))
                        )
                );
    }

    @Transactional
    public Mono<TripRoomMember> acceptInvitation(
            Long invitationId, String authenticatedEmail) {

        String email = authenticatedEmail.toLowerCase(Locale.ROOT);

        return invitationRepository.findById(invitationId)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invitation not found")))
                .flatMap(invitation -> {

                    if (!invitation.getInvitedEmail().equalsIgnoreCase(email)) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "This invitation belongs to another user"));
                    }

                    if (!"PENDING".equals(invitation.getStatus())) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "This invitation is no longer pending"));
                    }

                    return userRepository.findByEmail(email)
                            .switchIfEmpty(Mono.error(
                                    new ResponseStatusException(
                                            HttpStatus.NOT_FOUND,
                                            "User account not found")))
                            .flatMap(user ->
                                    memberRepository.findByRoomIdAndUserId(
                                            invitation.getRoomId(), user.getId())
                                    .flatMap(existing ->
                                            Mono.<TripRoomMember>error(
                                                    new ResponseStatusException(
                                                            HttpStatus.CONFLICT,
                                                            "You are already a room member")))
                                    .switchIfEmpty(Mono.defer(() -> {

                                        TripRoomMember member =
                                                new TripRoomMember();

                                        member.setRoomId(invitation.getRoomId());
                                        member.setUserId(user.getId());
                                        member.setRole(invitation.getRole());
                                        member.setJoinedAt(LocalDateTime.now());

                                        return memberRepository.save(member)
                                                .flatMap(savedMember -> {
                                                    invitation.setStatus("ACCEPTED");
                                                    invitation.setAcceptedAt(
                                                            LocalDateTime.now());

                                                    return invitationRepository
                                                            .save(invitation)
                                                            .thenReturn(savedMember);
                                                });
                                    }))
                            );
                });
    }

    public Flux<TripRoomMember> getRoomMembers(
            Long roomId, Long userId) {

        return requireMember(roomId, userId)
                .thenMany(memberRepository.findByRoomId(roomId));
    }

    public Mono<TripRoomMember> updateMemberRole(
            Long roomId, Long leaderId, Long memberUserId, String newRole) {

        String role = newRole.toUpperCase(Locale.ROOT);

        if (!role.equals("PLANNER") && !role.equals("VIEWER")) {
            return Mono.error(new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Role must be PLANNER or VIEWER"));
        }

        return requireLeader(roomId, leaderId)
                .then(memberRepository.findByRoomIdAndUserId(
                        roomId, memberUserId))
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Room member not found")))
                .flatMap(member -> {
                    if ("LEADER".equals(member.getRole())) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "The leader role cannot be changed here"));
                    }

                    member.setRole(role);
                    return memberRepository.save(member);
                });
    }

    private Mono<Void> requireLeader(Long roomId, Long userId) {

        return tripRoomRepository.findById(roomId)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Trip room not found")))
                .then(memberRepository.findByRoomIdAndUserId(roomId, userId))
                .filter(member -> "LEADER".equals(member.getRole()))
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Only the room leader can perform this action")))
                .then();
    }

    private Mono<Void> requireMember(Long roomId, Long userId) {

        return tripRoomRepository.findById(roomId)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Trip room not found")))
                .then(memberRepository.findByRoomIdAndUserId(roomId, userId))
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You are not a member of this trip room")))
                .then();
    }
}
