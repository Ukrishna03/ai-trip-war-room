package com.tripwarroom.analytics.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.tripwarroom.analytics.dto.MemberContributionResponse;
import com.tripwarroom.analytics.dto.TripAnalyticsResponse;
import com.tripwarroom.analytics.repository.TripAnalyticsRepository;
import com.tripwarroom.repository.TripRoomMemberRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class TripAnalyticsService {

    private final TripAnalyticsRepository analyticsRepository;
    private final TripRoomMemberRepository memberRepository;

    public TripAnalyticsService(
            TripAnalyticsRepository analyticsRepository,
            TripRoomMemberRepository memberRepository) {
        this.analyticsRepository = analyticsRepository;
        this.memberRepository = memberRepository;
    }

    public Mono<TripAnalyticsResponse> getRoomOverview(
            Long roomId, Long userId) {

        return requireMember(roomId, userId)
                .flatMap(member -> analyticsRepository.getRoomOverview(roomId));
    }

    public Flux<MemberContributionResponse> getMemberContributions(
            Long roomId, Long userId) {

        return requireMember(roomId, userId)
                .flatMapMany(member ->
                        analyticsRepository.getMemberContributions(roomId));
    }

    private Mono<com.tripwarroom.entity.TripRoomMember> requireMember(
            Long roomId, Long userId) {

        return memberRepository.findByRoomIdAndUserId(roomId, userId)
                .switchIfEmpty(Mono.error(
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "You are not a member of this trip room"
                        )
                ));
    }
}
