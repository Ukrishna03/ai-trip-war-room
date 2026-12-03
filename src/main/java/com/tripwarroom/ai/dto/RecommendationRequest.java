package com.tripwarroom.ai.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecommendationRequest(

        @NotBlank
        @Size(max = 100)
        String destination,

        @DecimalMin("0.01")
        BigDecimal budget,

        @Size(max = 10)
        List<String> preferences,

        @Size(max = 10)
        List<String> constraints,

        @Size(max = 1000)
        String additionalDetails

) {
}
