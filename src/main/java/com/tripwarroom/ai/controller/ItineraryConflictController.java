package com.tripwarroom.ai.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tripwarroom.ai.dto.PlanCheckRequest;
import com.tripwarroom.ai.dto.PlanConflictResponse;
import com.tripwarroom.ai.service.ItineraryConflictService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ai/itinerary")
public class ItineraryConflictController {

    private final ItineraryConflictService conflictService;

    public ItineraryConflictController(
            ItineraryConflictService conflictService) {

        this.conflictService = conflictService;
    }

    @PostMapping("/check-conflicts")
    public ResponseEntity<PlanConflictResponse> checkConflicts(
            @Valid @RequestBody PlanCheckRequest request) {

        return ResponseEntity.ok(
                conflictService.checkConflicts(request)
        );
    }
}
