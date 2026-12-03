package com.tripwarroom.repository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import com.tripwarroom.entity.TripPollVote;

public interface TripPollVoteRepository
        extends ReactiveCrudRepository<TripPollVote, Long> {

    Mono<Boolean> existsByPollIdAndUserId(Long pollId, Long userId);

    Flux<TripPollVote> findByPollId(Long pollId);

    Mono<Long> countByPollIdAndOptionId(Long pollId, Long optionId);
}
