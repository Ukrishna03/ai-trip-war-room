package com.tripwarroom.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.tripwarroom.dto.CreateActivityRequest;
import com.tripwarroom.dto.UpdateActivityRequest;
import com.tripwarroom.entity.ItineraryActivity;
import com.tripwarroom.entity.TripRoomMember;
import com.tripwarroom.repository.ItineraryRepository;
import com.tripwarroom.repository.TripRoomMemberRepository;
import com.tripwarroom.repository.TripRoomRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ItineraryService {

    @Autowired
    private ItineraryRepository itineraryRepository;

    @Autowired
    private TripRoomRepository tripRoomRepository;

    @Autowired
    private TripRoomMemberRepository memberRepository;

    public Mono<ItineraryActivity> createActivity(
            Long roomId, Long userId, CreateActivityRequest request) {

        return requireEditor(roomId, userId)
                .flatMap(member -> {

                    ItineraryActivity activity = new ItineraryActivity();

                    activity.setRoomId(roomId);
                    activity.setTitle(request.getTitle());
                    activity.setDescription(request.getDescription());
                    activity.setLocation(request.getLocation());
                    activity.setActivityDate(request.getActivityDate());
                    activity.setEstimatedCost(request.getEstimatedCost());
                    activity.setCreatedBy(userId);
                    activity.setCreatedAt(LocalDateTime.now());
                    activity.setUpdatedAt(LocalDateTime.now());

                    return itineraryRepository.save(activity);
                });
    }

    public Flux<ItineraryActivity> getActivities(
            Long roomId, Long userId) {

        return requireMember(roomId, userId)
                .thenMany(
                        itineraryRepository
                                .findByRoomIdOrderByActivityDateAsc(roomId));
    }

    public Mono<ItineraryActivity> updateActivity(
            Long roomId,
            Long activityId,
            Long userId,
            UpdateActivityRequest request) {

        return requireEditor(roomId, userId)
                .then(findActivity(roomId, activityId))
                .flatMap(activity -> {

                    activity.setTitle(request.getTitle());
                    activity.setDescription(request.getDescription());
                    activity.setLocation(request.getLocation());
                    activity.setActivityDate(request.getActivityDate());
                    activity.setEstimatedCost(request.getEstimatedCost());
                    activity.setUpdatedAt(LocalDateTime.now());

                    return itineraryRepository.save(activity);
                });
    }

    public Mono<Void> deleteActivity(
            Long roomId, Long activityId, Long userId) {

        return requireEditor(roomId, userId)
                .then(findActivity(roomId, activityId))
                .flatMap(itineraryRepository::delete);
    }

    private Mono<ItineraryActivity> findActivity(
            Long roomId, Long activityId) {

        return itineraryRepository.findById(activityId)
                .filter(activity -> activity.getRoomId().equals(roomId))
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Activity not found in this trip room")));
    }

    private Mono<TripRoomMember> requireMember(
            Long roomId, Long userId) {

        return tripRoomRepository.findById(roomId)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Trip room not found")))
                .then(memberRepository.findByRoomIdAndUserId(
                        roomId, userId))
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You are not a member of this trip room")));
    }

    private Mono<TripRoomMember> requireEditor(
            Long roomId, Long userId) {

        return requireMember(roomId, userId)
                .filter(member ->
                        "LEADER".equals(member.getRole())
                        || "PLANNER".equals(member.getRole()))
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Only LEADER or PLANNER can modify activities")));
    }
}
