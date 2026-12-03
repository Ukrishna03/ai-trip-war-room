package com.tripwarroom.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.tripwarroom.entity.TripRoomMember;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TripRoomMemberRepository
        extends ReactiveCrudRepository<TripRoomMember, Long> {

    Flux<TripRoomMember> findByRoomId(Long roomId);

    Mono<TripRoomMember> findByRoomIdAndUserId(
            Long roomId, Long userId);
}
