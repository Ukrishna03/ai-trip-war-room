package com.tripwarroom.ai.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.tripwarroom.ai.dto.ConciergeRequest;
import com.tripwarroom.ai.dto.ConciergeResponse;
import com.tripwarroom.ai.service.TravelKnowledgeService;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/ai/concierge")
public class ConciergeController {

    private final TravelKnowledgeService knowledgeService;

    public ConciergeController(TravelKnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @PostMapping("/search")
    @ResponseStatus(HttpStatus.OK)
    public Mono<ConciergeResponse> search(
            @Valid @RequestBody ConciergeRequest request) {
        return knowledgeService.search(request);
    }
}
