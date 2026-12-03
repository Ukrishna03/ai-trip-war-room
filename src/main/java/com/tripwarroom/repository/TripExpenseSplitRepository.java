package com.tripwarroom.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import com.tripwarroom.entity.TripExpenseSplit;
import reactor.core.publisher.Flux;

public interface TripExpenseSplitRepository extends ReactiveCrudRepository<TripExpenseSplit, Long> {

    Flux<TripExpenseSplit> findByExpenseId(Long expenseId);

    Flux<TripExpenseSplit> findByUserId(Long userId);
    
}