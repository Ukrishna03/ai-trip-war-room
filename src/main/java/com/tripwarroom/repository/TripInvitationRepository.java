package com.tripwarroom.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.tripwarroom.entity.TripInvitation;

import reactor.core.publisher.Mono;

public interface TripInvitationRepository
        extends ReactiveCrudRepository<TripInvitation, Long> {

    Mono<TripInvitation> findByRoomIdAndInvitedEmail(
            Long roomId, String invitedEmail);
}
