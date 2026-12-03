package com.tripwarroom.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import com.tripwarroom.entity.TripExpense;
import reactor.core.publisher.Flux;

public interface TripExpenseRepository extends ReactiveCrudRepository<TripExpense, Long> {

    Flux<TripExpense> findByRoomIdOrderByExpenseDateDesc(Long roomId);
    Flux<TripExpense> findByRoomId(Long roomId);
}