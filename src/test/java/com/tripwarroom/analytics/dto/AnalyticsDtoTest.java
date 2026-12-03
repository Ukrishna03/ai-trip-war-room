package com.tripwarroom.analytics.dto;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsDtoTest {

    @Test
    void shouldCreateTripAnalyticsResponse() {

        TripAnalyticsResponse response =
                new TripAnalyticsResponse(
                        1L, 3L, 5L, 10L, 2L, 4L,
                        new BigDecimal("10000.00"),
                        new BigDecimal("2500.00"),
                        new BigDecimal("7500.00"),
                        "INR"
                );

        assertEquals(1L, response.roomId());
        assertEquals(3L, response.memberCount());
        assertEquals(5L, response.activityCount());
        assertEquals(new BigDecimal("10000.00"),
                response.totalBudget());
        assertEquals("INR", response.currency());
    }

    @Test
    void shouldCreateMemberContributionResponse() {

        MemberContributionResponse response =
                new MemberContributionResponse(
                        2L,
                        "Test Member",
                        "PLANNER",
                        2L,
                        5L,
                        1L,
                        new BigDecimal("500.00")
                );

        assertEquals(2L, response.userId());
        assertEquals("Test Member", response.fullName());
        assertEquals("PLANNER", response.role());
        assertEquals(5L, response.messagesSent());
        assertEquals(new BigDecimal("500.00"),
                response.expensesPaid());
    }
}
