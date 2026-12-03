package com.tripwarroom.ai.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tripwarroom.ai.dto.ConciergeRequest;
import com.tripwarroom.ai.dto.ConciergeResponse;
import com.tripwarroom.ai.dto.ConciergeResponse.KnowledgeResult;
import com.tripwarroom.ai.dto.OllamaChatRequest.Message;
import com.tripwarroom.ai.entity.TravelKnowledge;

import reactor.core.publisher.Mono;

@Service
public class TravelKnowledgeService {

    private final KnowledgeRetriever retriever;
    private final RagContextBuilder contextBuilder;
    private final RagPromptBuilder promptBuilder;
    private final OllamaAiService ollamaAiService;

    public TravelKnowledgeService(
            KnowledgeRetriever retriever,
            RagContextBuilder contextBuilder,
            RagPromptBuilder promptBuilder,
            OllamaAiService ollamaAiService) {

        this.retriever = retriever;
        this.contextBuilder = contextBuilder;
        this.promptBuilder = promptBuilder;
        this.ollamaAiService = ollamaAiService;
    }

    public Mono<ConciergeResponse> search(
            ConciergeRequest request) {

        return Mono.fromSupplier(() ->
                retriever.retrieve(
                        request.getQuestion(),
                        request.getDestination()
                )
        ).flatMap(results -> {

            List<KnowledgeResult> sources = results.stream()
                    .map(item -> new KnowledgeResult(
                            item.getTitle(),
                            item.getDestination(),
                            item.getCategory(),
                            item.getContent()
                    ))
                    .toList();

            if (results.isEmpty()) {

                return Mono.just(new ConciergeResponse(
                        "I could not find relevant information "
                        + "in the current travel knowledge dataset. "
                        + "Please try another question or destination.",
                        sources
                ));
            }

            String context = contextBuilder.buildContext(results);

            List<Message> messages = promptBuilder.buildMessages(
                    request.getQuestion(),
                    context
            );

            return ollamaAiService.generateAnswer(messages)
                    .map(answer ->
                            new ConciergeResponse(answer, sources)
                    );
        });
    }
}
