package com.tripwarroom.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.tripwarroom.entity.ChatMessage;

import reactor.core.publisher.Flux;

public interface ChatMessageRepository
        extends ReactiveCrudRepository<ChatMessage, Long> {

    Flux<ChatMessage> findByRoomIdOrderByCreatedAtAsc(Long roomId);
}
