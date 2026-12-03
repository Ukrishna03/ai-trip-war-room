
package com.tripwarroom.websocket;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.CloseStatus;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import com.tripwarroom.entity.ChatMessage;
import com.tripwarroom.repository.UserRepository;
import com.tripwarroom.security.WebSocketTokenService;
import com.tripwarroom.service.ChatService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

@Component
public class TripWebSocketHandler implements WebSocketHandler {

    private final ChatService chatService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final WebSocketTokenService tokenService;
    private final WebSocketConnectionRegistry connectionRegistry;
    private final List<String> allowedOrigins;

    private final ConcurrentHashMap<Long, RoomChannel> roomChannels =
            new ConcurrentHashMap<>();

    public TripWebSocketHandler(
            ChatService chatService,
            UserRepository userRepository,
            ObjectMapper objectMapper,
            WebSocketTokenService tokenService,
            WebSocketConnectionRegistry connectionRegistry,
            @Value("${tripwarroom.websocket.allowed-origins:http://localhost:3000}")
            List<String> allowedOrigins) {

        this.chatService = chatService;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
        this.tokenService = tokenService;
        this.connectionRegistry = connectionRegistry;
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public Mono<Void> handle(WebSocketSession session) {

        Long roomId;

        try {
            roomId = extractRoomId(
                    session.getHandshakeInfo().getUri()
            );

            validateOrigin(session);

        } catch (Exception exception) {
            return session.close(CloseStatus.POLICY_VIOLATION);
        }

        return session.getHandshakeInfo()
                .getPrincipal()
                .ofType(JwtAuthenticationToken.class)
                .switchIfEmpty(Mono.error(
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "JWT authentication required"
                        )
                ))
                .flatMap(authentication ->

                        tokenService.validateToken(
                                authentication.getToken().getTokenValue()
                        ).flatMap(jwt ->

                                userRepository.findByEmail(
                                        jwt.getSubject()
                                ).switchIfEmpty(Mono.error(
                                        new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED,
                                                "User account not found"
                                        )
                                )).flatMap(user ->
                                        startRoomSession(
                                                session,
                                                roomId,
                                                user.getId()
                                        )
                                )
                        )
                )
                .onErrorResume(error ->
                        session.close(CloseStatus.POLICY_VIOLATION)
                );
    }

    private Mono<Void> startRoomSession(
            WebSocketSession session,
            Long roomId,
            Long userId) {

        // Verify room membership before registering the connection.

        return chatService.getChatHistory(roomId, userId)
                .collectList()
                .flatMap(history -> {

                    AtomicBoolean firstConnection =
                            new AtomicBoolean(false);

                    RoomChannel roomChannel = roomChannels.compute(
                            roomId,
                            (id, existingChannel) -> {

                                RoomChannel channel = existingChannel;

                                if (channel == null) {
                                    channel = new RoomChannel();
                                }

                                int userConnectionCount =
                                        connectionRegistry.addConnection(
                                                roomId,
                                                userId
                                        );

                                if (userConnectionCount == 1) {
                                    firstConnection.set(true);
                                }

                                return channel;
                            }
                    );

                    if (firstConnection.get()) {
                        roomChannel.emitEvent(
                                "USER_JOINED",
                                userId
                        );
                    }

                    Flux<String> chatHistory =
                            Flux.fromIterable(history)
                                    .map(this::toJson);

                    Flux<String> outgoingMessages =
                            Flux.concat(
                                    chatHistory,
                                    roomChannel.messages.asFlux()
                            );

                    Mono<Void> outbound =
                            session.send(
                                    outgoingMessages.map(
                                            session::textMessage
                                    )
                            );

                    Mono<Void> inbound =
                            session.receive()
                                    .map(WebSocketMessage::getPayloadAsText)
                                    .concatMap(payload ->
                                            processMessage(
                                                    payload,
                                                    roomId,
                                                    userId,
                                                    roomChannel
                                            )
                                    )
                                    .then();

                    return Mono.firstWithSignal(
                            inbound,
                            outbound
                    )
                    .doFinally(signal ->
                            removeConnection(roomId, userId)
                    )
                    .then();
                });
    }

    private Mono<Void> processMessage(
            String payload,
            Long roomId,
            Long userId,
            RoomChannel roomChannel) {

        return Mono.defer(() -> {

            try {
                JsonNode json = objectMapper.readTree(payload);

                if (json == null) {
                    return Mono.empty();
                }

                JsonNode messageNode = json.get("message");

                if (messageNode == null || !messageNode.isTextual()) {
                    return Mono.empty();
                }

                String message = messageNode.asText().trim();

                if (message.isBlank() || message.length() > 2000) {
                    return Mono.empty();
                }

                return chatService.sendMessage(
                        roomId,
                        userId,
                        message
                ).doOnNext(savedMessage ->
                        roomChannel.emitMessage(toJson(savedMessage))
                ).then();

            } catch (Exception exception) {
                return Mono.empty();
            }
        });
    }

    private void removeConnection(
            Long roomId,
            Long userId) {

        roomChannels.computeIfPresent(
                roomId,
                (id, currentChannel) -> {

                    int remainingUserConnections =
                            connectionRegistry.removeConnection(
                                    roomId,
                                    userId
                            );

                    if (remainingUserConnections == 0) {
                        currentChannel.emitEvent(
                                "USER_LEFT",
                                userId
                        );
                    }

                    if (connectionRegistry.getConnectionCount(roomId) == 0) {
                        return null;
                    }

                    return currentChannel;
                }
        );
    }

    private void validateOrigin(WebSocketSession session) {

        String origin = session.getHandshakeInfo()
                .getHeaders()
                .getFirst("Origin");

        if (origin == null || !allowedOrigins.contains(origin)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "WebSocket origin is not allowed"
            );
        }
    }

    private String toJson(ChatMessage message) {

        try {
            return objectMapper.writeValueAsString(message);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to serialize chat message",
                    exception
            );
        }
    }

    private Long extractRoomId(URI uri) {

        String[] segments = uri.getPath().split("/");

        if (segments.length != 4
                || !"ws".equals(segments[1])
                || !"trips".equals(segments[2])) {

            throw new IllegalArgumentException(
                    "Invalid WebSocket room path"
            );
        }

        Long roomId = Long.parseLong(segments[3]);

        if (roomId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid room ID"
            );
        }

        return roomId;
    }

    private class RoomChannel {

        private final Sinks.Many<String> messages =
                Sinks.many()
                        .multicast()
                        .onBackpressureBuffer();

        void emitMessage(String message) {
            messages.tryEmitNext(message);
        }

        void emitEvent(String eventType, Long userId) {

            try {
                String event = objectMapper.writeValueAsString(
                        Map.of(
                                "type", eventType,
                                "userId", userId
                        )
                );

                messages.tryEmitNext(event);

            } catch (Exception exception) {
                throw new IllegalStateException(
                        "Unable to create presence event",
                        exception
                );
            }
        }
    }
}
