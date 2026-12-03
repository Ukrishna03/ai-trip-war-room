package com.tripwarroom.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tripwarroom.dto.CreateTripRoomRequest;
import com.tripwarroom.dto.UpdateTripRoomRequest;
import com.tripwarroom.entity.TripRoom;
import com.tripwarroom.entity.TripRoomMember;
import com.tripwarroom.repository.TripRoomMemberRepository;
import com.tripwarroom.repository.TripRoomRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class TripRoomService {

    @Autowired
    private TripRoomRepository tripRoomRepository;

    @Autowired
    private TripRoomMemberRepository tripRoomMemberRepository;

    @Transactional
    public Mono<TripRoom> createTripRoom(
            CreateTripRoomRequest request, Long userId) {

        TripRoom room = new TripRoom();

        room.setRoomName(request.getRoomName());
        room.setDestination(request.getDestination());
        room.setStartDate(request.getStartDate());
        room.setEndDate(request.getEndDate());
        room.setCreatedBy(userId);
        room.setCreatedAt(LocalDateTime.now());

        return tripRoomRepository.save(room)
                .flatMap(savedRoom -> {

                    TripRoomMember leader = new TripRoomMember();

                    leader.setRoomId(savedRoom.getId());
                    leader.setUserId(userId);
                    leader.setRole("LEADER");
                    leader.setJoinedAt(LocalDateTime.now());

                    return tripRoomMemberRepository.save(leader)
                            .thenReturn(savedRoom);
                });
    }

    public Flux<TripRoom> getMyTripRooms(Long userId) {
        return tripRoomRepository.findByCreatedBy(userId);
    }

    public Mono<TripRoom> getTripRoomById(Long roomId, Long userId) {
        return findOwnedRoom(roomId, userId);
    }

    public Mono<TripRoom> updateTripRoom(
            Long roomId, Long userId, UpdateTripRoomRequest request) {

        return findOwnedRoom(roomId, userId)
                .flatMap(room -> {

                    if (!request.getEndDate().isAfter(request.getStartDate())) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "End date must be after start date"));
                    }

                    room.setRoomName(request.getRoomName());
                    room.setDestination(request.getDestination());
                    room.setStartDate(request.getStartDate());
                    room.setEndDate(request.getEndDate());

                    return tripRoomRepository.save(room);
                });
    }

    public Mono<Void> deleteTripRoom(Long roomId, Long userId) {
        return findOwnedRoom(roomId, userId)
                .flatMap(tripRoomRepository::delete);
    }

    private Mono<TripRoom> findOwnedRoom(Long roomId, Long userId) {

        return tripRoomRepository.findById(roomId)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Trip room not found")))
                .filter(room -> room.getCreatedBy().equals(userId))
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You are not allowed to access this trip room")));
    }
}
