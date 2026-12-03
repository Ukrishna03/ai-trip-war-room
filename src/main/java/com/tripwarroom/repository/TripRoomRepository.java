
package com.tripwarroom.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.tripwarroom.entity.TripRoom;

import reactor.core.publisher.Flux;

public interface TripRoomRepository
        extends ReactiveCrudRepository<TripRoom, Long> {

    Flux<TripRoom> findByCreatedBy(Long createdBy);
}
