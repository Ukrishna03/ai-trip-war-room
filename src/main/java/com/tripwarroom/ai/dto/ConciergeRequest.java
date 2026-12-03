package com.tripwarroom.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ConciergeRequest {

    @NotBlank(message = "Question is required")
    @Size(max = 1000, message = "Question is too long")
    private String question;

    private String destination;

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }
}
