package com.tripwarroom.ai.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tripwarroom.ai.dto.OllamaChatRequest.Message;
import com.tripwarroom.ai.dto.RecommendationRequest;
import com.tripwarroom.ai.dto.RecommendationResponse;
import com.tripwarroom.ai.dto.RecommendationResponse.Source;
import com.tripwarroom.ai.entity.TravelKnowledge;

import reactor.core.publisher.Mono;

@Service
public class RecommendationService {

    private final KnowledgeRetriever retriever;
    private final RagContextBuilder contextBuilder;
    private final RecommendationPromptBuilder promptBuilder;
    private final OllamaAiService ollamaAiService;

    public RecommendationService(
            KnowledgeRetriever retriever,
            RagContextBuilder contextBuilder,
            RecommendationPromptBuilder promptBuilder,
            OllamaAiService ollamaAiService) {

        this.retriever = retriever;
        this.contextBuilder = contextBuilder;
        this.promptBuilder = promptBuilder;
        this.ollamaAiService = ollamaAiService;
    }

    public Mono<RecommendationResponse> recommend(
            RecommendationRequest request) {

        String searchQuestion = buildSearchQuestion(request);

        return Mono.fromSupplier(() ->
                retriever.retrieve(
                        searchQuestion,
                        request.destination()
                )
        ).flatMap(results -> {

            if (results.isEmpty()) {
                return Mono.just(
                        new RecommendationResponse(
                                request.destination(),
                                "I could not find relevant information "
                                + "in the current travel knowledge base. "
                                + "Please try another destination or "
                                + "provide more planning details.",
                                List.of()
                        )
                );
            }

            String context =
                    contextBuilder.buildContext(results);

            List<Message> messages =
                    promptBuilder.buildMessages(request, context);

            List<Source> sources = results.stream()
                    .map(item -> new Source(
                            item.getTitle(),
                            item.getCategory(),
                            item.getContent()
                    ))
                    .toList();

            return ollamaAiService.generateAnswer(messages)
                    .map(answer ->
                            new RecommendationResponse(
                                    request.destination(),
                                    answer,
                                    sources
                            )
                    );
        });
    }

    private String buildSearchQuestion(
            RecommendationRequest request) {

        StringBuilder question = new StringBuilder();

        question.append("Group travel recommendations ");

        question.append(request.destination());

        if (request.preferences() != null) {
            question.append(" ")
                    .append(String.join(
                            " ",
                            request.preferences()
                    ));
        }

        if (request.constraints() != null) {
            question.append(" ")
                    .append(String.join(
                            " ",
                            request.constraints()
                    ));
        }

        if (request.additionalDetails() != null) {
            question.append(" ")
                    .append(request.additionalDetails());
        }

        question.append(" budget planning activities itinerary");

        return question.toString();
    }
}
