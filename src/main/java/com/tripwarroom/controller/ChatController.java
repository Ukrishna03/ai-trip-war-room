package com.tripwarroom.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.tripwarroom.dto.SendMessageRequest;
import com.tripwarroom.entity.ChatMessage;
import com.tripwarroom.repository.UserRepository;
import com.tripwarroom.service.ChatService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/trips/rooms/{roomId}/chat")
@Validated
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/messages")
    public Mono<ResponseEntity<ChatMessage>> sendMessage(
            @PathVariable Long roomId,
            @Valid @RequestBody SendMessageRequest request,
            @org.springframework.security.core.annotation.AuthenticationPrincipal Jwt jwt) {

        return userRepository.findByEmail(jwt.getSubject())
                .switchIfEmpty(Mono.error(
                        new IllegalStateException("Authenticated user not found")))
                .flatMap(user -> chatService.sendMessage(
                        roomId, user.getId(), request.getMessage()))
                .map(savedMessage ->
                        ResponseEntity.status(HttpStatus.CREATED).body(savedMessage));
    }

    @GetMapping("/messages")
    public Flux<ChatMessage> getChatHistory(
            @PathVariable Long roomId,
            @org.springframework.security.core.annotation.AuthenticationPrincipal Jwt jwt) {

        return userRepository.findByEmail(jwt.getSubject())
                .flatMapMany(user ->
                        chatService.getChatHistory(roomId, user.getId()));
    }
}
