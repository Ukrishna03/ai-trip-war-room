package com.tripwarroom.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.tripwarroom.entity.ItineraryActivity;

import reactor.core.publisher.Flux;

public interface ItineraryRepository
        extends ReactiveCrudRepository<ItineraryActivity, Long> {

    Flux<ItineraryActivity> findByRoomIdOrderByActivityDateAsc(Long roomId);
}
