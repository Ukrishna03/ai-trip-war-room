package com.tripwarroom.ai.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tripwarroom.ai.entity.TravelKnowledge;

@Service
public class RagContextBuilder {

    public String buildContext(List<TravelKnowledge> knowledge) {

        if (knowledge.isEmpty()) {
            return "No relevant travel information was found.";
        }

        StringBuilder context = new StringBuilder();

        context.append("TRAVEL KNOWLEDGE CONTEXT\n");
        context.append("Use only the following information.\n\n");

        for (int i = 0; i < knowledge.size(); i++) {

            TravelKnowledge item = knowledge.get(i);

            context.append("Source ").append(i + 1).append("\n");

            context.append("Destination: ")
                    .append(item.getDestination()).append("\n");

            context.append("Title: ")
                    .append(item.getTitle()).append("\n");

            context.append("Category: ")
                    .append(item.getCategory()).append("\n");

            context.append("Information: ")
                    .append(item.getContent()).append("\n\n");
        }

        context.append(
                "Do not invent prices, operating hours, "
                + "venue details or other unsupported facts."
        );

        return context.toString();
    }
}
