
package com.tripwarroom.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.tripwarroom.entity.User;

import reactor.core.publisher.Mono;

public interface UserRepository extends ReactiveCrudRepository<User, Long> {

    Mono<User> findByEmail(String email);

    Mono<Boolean> existsByEmail(String email);

}
