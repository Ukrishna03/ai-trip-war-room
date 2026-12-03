package com.tripwarroom.analytics.service;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.tripwarroom.analytics.dto.MemberContributionResponse;
import com.tripwarroom.analytics.dto.TripAnalyticsResponse;
import com.tripwarroom.analytics.repository.TripAnalyticsRepository;
import com.tripwarroom.entity.TripRoomMember;
import com.tripwarroom.repository.TripRoomMemberRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TripAnalyticsServiceTest {

    @Mock
    private TripAnalyticsRepository analyticsRepository;

    @Mock
    private TripRoomMemberRepository memberRepository;

    private TripAnalyticsService analyticsService;

    private TripAnalyticsResponse overview;

    @BeforeEach
    void setUp() {
        analyticsService = new TripAnalyticsService(
                analyticsRepository, memberRepository);

        overview = new TripAnalyticsResponse(
                1L, 3L, 5L, 10L, 2L, 4L,
                new BigDecimal("10000.00"),
                new BigDecimal("2500.00"),
                new BigDecimal("7500.00"),
                "INR"
        );
    }

    @Test
    void shouldReturnAnalyticsForRoomMember() {

        when(memberRepository.findByRoomIdAndUserId(1L, 2L))
                .thenReturn(Mono.just(mock(TripRoomMember.class)));

        when(analyticsRepository.getRoomOverview(1L))
                .thenReturn(Mono.just(overview));

        StepVerifier.create(analyticsService.getRoomOverview(1L, 2L))
                .expectNext(overview)
                .verifyComplete();

        verify(analyticsRepository).getRoomOverview(1L);
    }

    @Test
    void shouldRejectNonMember() {

        when(memberRepository.findByRoomIdAndUserId(1L, 2L))
                .thenReturn(Mono.empty());

        StepVerifier.create(analyticsService.getRoomOverview(1L, 2L))
                .expectErrorMatches(error ->
                        error instanceof ResponseStatusException
                        && ((ResponseStatusException) error).getStatusCode()
                                .equals(HttpStatus.FORBIDDEN))
                .verify();

        verify(analyticsRepository, never()).getRoomOverview(1L);
    }

    @Test
    void shouldReturnMemberContributions() {

        MemberContributionResponse contribution =
                new MemberContributionResponse(
                        2L, "Test Member", "PLANNER",
                        2L, 5L, 1L,
                        new BigDecimal("500.00")
                );

        when(memberRepository.findByRoomIdAndUserId(1L, 2L))
                .thenReturn(Mono.just(mock(TripRoomMember.class)));

        when(analyticsRepository.getMemberContributions(1L))
                .thenReturn(Flux.just(contribution));

        StepVerifier.create(
                analyticsService.getMemberContributions(1L, 2L))
                .expectNext(contribution)
                .verifyComplete();
    }
}
