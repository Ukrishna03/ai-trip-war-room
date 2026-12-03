package com.tripwarroom.ai.service;

import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.tripwarroom.ai.dto.OllamaChatRequest;
import com.tripwarroom.ai.dto.OllamaChatResponse;

import reactor.core.publisher.Mono;

@Service
public class OllamaAiService {

    private final WebClient webClient;
    private final String model;

    public OllamaAiService(
            @Value("${tripwarroom.ai.ollama.base-url}")
            String baseUrl,

            @Value("${tripwarroom.ai.ollama.model}")
            String model) {

        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();

        this.model = model;
    }

    public Mono<String> generateAnswer(
            List<OllamaChatRequest.Message> messages) {

        OllamaChatRequest request = new OllamaChatRequest(
                model,
                messages,
                false
        );

        return webClient.post()
                .uri("/api/chat")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(OllamaChatResponse.class)
                .map(response -> {

                    if (response.message() == null
                            || response.message().content() == null
                            || response.message().content().isBlank()) {

                        throw new IllegalStateException(
                                "Ollama returned an empty response"
                        );
                    }

                    return response.message().content();
                })
                .timeout(Duration.ofSeconds(120))
                .onErrorMap(exception ->
                        new IllegalStateException(
                                "Unable to generate an AI response. "
                                + "Check whether Ollama is running "
                                + "and the selected model is available.",
                                exception
                        )
                );
    }
}
