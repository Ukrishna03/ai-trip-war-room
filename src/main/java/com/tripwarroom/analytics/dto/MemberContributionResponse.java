package com.tripwarroom.analytics.dto;

import java.math.BigDecimal;

public record MemberContributionResponse(
        Long userId,
        String fullName,
        String role,
        Long activitiesCreated,
        Long messagesSent,
        Long votesCast,
        BigDecimal expensesPaid
) {
}
