package com.tripwarroom.ai.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.tripwarroom.ai.dto.OllamaChatRequest.Message;
import com.tripwarroom.ai.dto.RecommendationRequest;

@Service
public class RecommendationPromptBuilder {

    public List<Message> buildMessages(
            RecommendationRequest request,
            String context) {

        String systemPrompt = """
                You are the AI Trip Recommendation Assistant
                of AI Trip War Room.

                Recommend practical group travel activities
                using the supplied travel knowledge.

                Follow these rules:

                1. Prioritise the supplied travel knowledge.
                2. Never invent venues, prices, operating hours,
                   transport services or local travel facts.
                3. Respect the user's budget and constraints.
                4. Match recommendations to the group's preferences.
                5. Clearly identify suggestions that are general
                   planning advice rather than verified facts.
                6. If relevant information is unavailable,
                   clearly explain that limitation.
                7. Do not claim that a recommendation is available
                   or currently operating without verified data.
                8. Organise your response with clear headings
                   and practical explanations.
                """;

        String userPrompt = """
                Destination: %s

                Budget: %s

                Group preferences: %s

                Travel constraints: %s

                Additional details: %s

                Available travel knowledge:
                %s

                Prepare recommendations that respect these details.
                """.formatted(
                request.destination(),
                request.budget() == null
                        ? "Not specified"
                        : request.budget().toPlainString(),
                formatList(request.preferences()),
                formatList(request.constraints()),
                request.additionalDetails() == null
                        ? "None"
                        : request.additionalDetails(),
                context
        );

        return List.of(
                new Message("system", systemPrompt),
                new Message("user", userPrompt)
        );
    }

    private String formatList(List<String> values) {

        if (values == null || values.isEmpty()) {
            return "Not specified";
        }

        return String.join(", ", values);
    }
}
