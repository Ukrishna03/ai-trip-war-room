package com.tripwarroom.repository;

import reactor.core.publisher.Flux;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import com.tripwarroom.entity.TripPollOption;

public interface TripPollOptionRepository
        extends ReactiveCrudRepository<TripPollOption, Long> {

    Flux<TripPollOption> findByPollId(Long pollId);
}
