package com.tripwarroom.ai.service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.tripwarroom.ai.dto.PlanCheckRequest;
import com.tripwarroom.ai.dto.PlanConflictResponse;
import com.tripwarroom.ai.dto.PlannedActivityRequest;
import com.tripwarroom.ai.dto.PlanConflictResponse.ScheduleConflict;

@Service
public class ItineraryConflictService {

    public PlanConflictResponse checkConflicts(
            PlanCheckRequest request) {

        List<PlannedActivityRequest> activities =
                request.activities().stream()
                        .sorted(Comparator.comparing(
                                PlannedActivityRequest::startTime
                        ))
                        .toList();

        List<ScheduleConflict> conflicts =
                new ArrayList<>();

        int bufferMinutes =
                request.minimumTravelBufferMinutes() == null
                        ? 30
                        : request.minimumTravelBufferMinutes();

        // Check invalid activity time ranges.
        for (PlannedActivityRequest activity : activities) {

            if (!activity.endTime().isAfter(
                    activity.startTime())) {

                conflicts.add(new ScheduleConflict(
                        "INVALID_TIME_RANGE",
                        activity.title(),
                        activity.title(),
                        "The activity end time must be after "
                        + "its start time."
                ));
            }
        }

        // Detect overlapping activities.
        for (int i = 0; i < activities.size(); i++) {

            PlannedActivityRequest first = activities.get(i);

            if (!first.endTime().isAfter(first.startTime())) {
                continue;
            }

            for (int j = i + 1; j < activities.size(); j++) {

                PlannedActivityRequest second = activities.get(j);

                if (!second.startTime().isBefore(first.endTime())) {
                    break;
                }

                if (!second.endTime().isAfter(second.startTime())) {
                    continue;
                }

                conflicts.add(new ScheduleConflict(
                        "OVERLAPPING_ACTIVITIES",
                        first.title(),
                        second.title(),
                        "These activities have overlapping schedules."
                ));
            }
        }

        // Check travel buffer between consecutive activities.
        for (int i = 0; i < activities.size() - 1; i++) {

            PlannedActivityRequest first = activities.get(i);
            PlannedActivityRequest second = activities.get(i + 1);

            if (!first.endTime().isAfter(first.startTime())
                    || !second.endTime().isAfter(second.startTime())) {
                continue;
            }

            if (second.startTime().isBefore(first.endTime())) {
                continue;
            }

            boolean differentLocation =
                    !first.location().trim().equalsIgnoreCase(
                            second.location().trim()
                    );

            if (!differentLocation) {
                continue;
            }

            long availableMinutes = Duration.between(
                    first.endTime(),
                    second.startTime()
            ).toMinutes();

            if (availableMinutes < bufferMinutes) {

                conflicts.add(new ScheduleConflict(
                        "INSUFFICIENT_TRAVEL_BUFFER",
                        first.title(),
                        second.title(),
                        "Only " + availableMinutes
                        + " minutes are available between activities, "
                        + "but the requested minimum is "
                        + bufferMinutes + " minutes."
                ));
            }
        }

        return new PlanConflictResponse(
                request.destination(),
                !conflicts.isEmpty(),
                activities,
                conflicts
        );
    }
}
