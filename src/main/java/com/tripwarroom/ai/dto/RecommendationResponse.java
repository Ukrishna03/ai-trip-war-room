package com.tripwarroom.ai.dto;

import java.util.List;

public record RecommendationResponse(
        String destination,
        String recommendations,
        List<Source> sources
) {

    public record Source(
            String title,
            String category,
            String content
    ) {
    }
}
