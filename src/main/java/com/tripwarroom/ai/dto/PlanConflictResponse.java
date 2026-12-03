package com.tripwarroom.ai.dto;

import java.util.List;

public record PlanConflictResponse(
        String destination,
        boolean conflictDetected,
        List<PlannedActivityRequest> chronologicalSchedule,
        List<ScheduleConflict> conflicts
) {

    public record ScheduleConflict(
            String type,
            String firstActivity,
            String secondActivity,
            String description
    ) {
    }
}
