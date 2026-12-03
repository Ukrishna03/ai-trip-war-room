package com.tripwarroom.ai.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record PlanCheckRequest(

        @NotBlank
        @Size(max = 100)
        String destination,

        @NotEmpty
        @Size(max = 50)
        List<@Valid PlannedActivityRequest> activities,

        @Min(0)
        Integer minimumTravelBufferMinutes

) {
}
