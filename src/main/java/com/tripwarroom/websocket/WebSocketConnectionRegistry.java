
package com.tripwarroom.websocket;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

@Component
public class WebSocketConnectionRegistry {

    private final Map<Long, Map<Long, AtomicInteger>> connections =
            new ConcurrentHashMap<>();

    public int addConnection(Long roomId, Long userId) {

        AtomicInteger count = connections
                .computeIfAbsent(
                        roomId,
                        id -> new ConcurrentHashMap<>()
                )
                .computeIfAbsent(
                        userId,
                        id -> new AtomicInteger()
                );

        return count.incrementAndGet();
    }

    public int removeConnection(Long roomId, Long userId) {

        Map<Long, AtomicInteger> roomConnections =
                connections.get(roomId);

        if (roomConnections == null) {
            return 0;
        }

        AtomicInteger count = roomConnections.get(userId);

        if (count == null) {
            return 0;
        }

        int remaining = count.updateAndGet(
                value -> Math.max(0, value - 1)
        );

        if (remaining == 0) {
            roomConnections.remove(userId, count);
        }

        if (roomConnections.isEmpty()) {
            connections.remove(roomId, roomConnections);
        }

        return remaining;
    }

    public boolean isUserConnected(Long roomId, Long userId) {

        Map<Long, AtomicInteger> roomConnections =
                connections.get(roomId);

        return roomConnections != null
                && roomConnections.containsKey(userId);
    }

    public Set<Long> getConnectedUsers(Long roomId) {

        Map<Long, AtomicInteger> roomConnections =
                connections.get(roomId);

        if (roomConnections == null) {
            return Set.of();
        }

        return Set.copyOf(roomConnections.keySet());
    }

    public int getConnectionCount(Long roomId) {

        Map<Long, AtomicInteger> roomConnections =
                connections.get(roomId);

        if (roomConnections == null) {
            return 0;
        }

        return roomConnections.values().stream()
                .mapToInt(AtomicInteger::get)
                .sum();
    }
}
