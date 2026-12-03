package com.tripwarroom.ai.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PlannedActivityRequest(

        @NotBlank
        @Size(max = 255)
        String title,

        @NotNull
        LocalDateTime startTime,

        @NotNull
        LocalDateTime endTime,

        @NotBlank
        @Size(max = 255)
        String location

) {
}
