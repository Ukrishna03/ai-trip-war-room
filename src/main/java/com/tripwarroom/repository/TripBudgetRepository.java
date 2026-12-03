package com.tripwarroom.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import com.tripwarroom.entity.TripBudget;
import reactor.core.publisher.Mono;

public interface TripBudgetRepository extends ReactiveCrudRepository<TripBudget, Long> {

    Mono<TripBudget> findByRoomId(Long roomId);
}