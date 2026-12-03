package com.tripwarroom.repository;

import reactor.core.publisher.Flux;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import com.tripwarroom.entity.TripPoll;

public interface TripPollRepository extends ReactiveCrudRepository<TripPoll, Long> {

    Flux<TripPoll> findByRoomIdOrderByCreatedAtDesc(Long roomId);
}
