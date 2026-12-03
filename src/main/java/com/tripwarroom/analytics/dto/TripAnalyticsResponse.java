package com.tripwarroom.analytics.dto;

import java.math.BigDecimal;

public record TripAnalyticsResponse(
        Long roomId,
        Long memberCount,
        Long activityCount,
        Long messageCount,
        Long pollCount,
        Long voteCount,
        BigDecimal totalBudget,
        BigDecimal totalSpent,
        BigDecimal remainingBudget,
        String currency
) {
}
