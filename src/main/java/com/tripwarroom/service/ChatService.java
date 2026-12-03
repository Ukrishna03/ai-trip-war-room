package com.tripwarroom.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.tripwarroom.entity.ChatMessage;
import com.tripwarroom.repository.ChatMessageRepository;
import com.tripwarroom.repository.TripRoomMemberRepository;
import com.tripwarroom.repository.TripRoomRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private TripRoomRepository tripRoomRepository;

    @Autowired
    private TripRoomMemberRepository tripRoomMemberRepository;

    public Mono<ChatMessage> sendMessage(
            Long roomId, Long userId, String message) {

        return requireMember(roomId, userId)
                .then(Mono.defer(() -> {

                    ChatMessage chatMessage = new ChatMessage();
                    chatMessage.setRoomId(roomId);
                    chatMessage.setSenderId(userId);
                    chatMessage.setMessage(message.trim());
                    chatMessage.setCreatedAt(LocalDateTime.now());

                    return chatMessageRepository.save(chatMessage);
                }));
    }

    public Flux<ChatMessage> getChatHistory(Long roomId, Long userId) {

        return requireMember(roomId, userId)
                .thenMany(chatMessageRepository
                        .findByRoomIdOrderByCreatedAtAsc(roomId));
    }

    private Mono<Void> requireMember(Long roomId, Long userId) {

        return tripRoomRepository.existsById(roomId)
                .flatMap(roomExists -> {

                    if (!roomExists) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Trip room not found"));
                    }

                    return tripRoomMemberRepository
                            .findByRoomIdAndUserId(roomId, userId)
                            .switchIfEmpty(Mono.error(
                                    new ResponseStatusException(
                                            HttpStatus.FORBIDDEN,
                                            "You are not a member of this trip room")))
                            .then();
                });
    }
}
