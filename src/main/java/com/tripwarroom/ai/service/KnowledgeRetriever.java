package com.tripwarroom.ai.service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.tripwarroom.ai.entity.TravelKnowledge;

@Service
public class KnowledgeRetriever {

    private static final Set<String> STOP_WORDS = Set.of(
            "the", "and", "for", "are", "was",
            "with", "how", "what", "where", "when",
            "can", "you", "our", "from", "about",
            "this", "that", "trip", "please"
    );

    private static final Pattern WORD_PATTERN =
            Pattern.compile("[a-z0-9]+");

    private final List<TravelKnowledge> knowledgeBase;

    public KnowledgeRetriever(TravelKnowledgeLoader loader) {
        this.knowledgeBase = loader.loadKnowledgeBase();
    }

    public List<TravelKnowledge> retrieve(
            String question,
            String destination) {

        List<String> keywords = WORD_PATTERN
                .matcher(question.toLowerCase(Locale.ROOT))
                .results()
                .map(match -> match.group())
                .filter(word -> word.length() >= 3)
                .filter(word -> !STOP_WORDS.contains(word))
                .distinct()
                .toList();

        return knowledgeBase.stream()

                .filter(item ->
                        destination == null
                        || destination.isBlank()
                        || item.getDestination().equalsIgnoreCase(
                                destination.trim())
                        || item.getDestination().equalsIgnoreCase("General")
                )

                .map(item -> new ScoredKnowledge(
                        item,
                        calculateScore(item, keywords, destination)
                ))

                .filter(item -> item.score() > 0)

                .sorted(Comparator.comparingInt(
                        ScoredKnowledge::score
                ).reversed())

                .limit(5)

                .map(ScoredKnowledge::knowledge)

                .toList();
    }

    private int calculateScore(
            TravelKnowledge item,
            List<String> keywords,
            String destination) {

        int score = 0;

        String title = item.getTitle().toLowerCase(Locale.ROOT);
        String category = item.getCategory().toLowerCase(Locale.ROOT);
        String tags = item.getTags().toLowerCase(Locale.ROOT);
        String content = item.getContent().toLowerCase(Locale.ROOT);

        for (String word : keywords) {

            if (title.contains(word)) {
                score += 4;
            }

            if (category.contains(word)) {
                score += 3;
            }

            if (tags.contains(word)) {
                score += 3;
            }

            if (content.contains(word)) {
                score += 1;
            }
        }

        if (destination != null
                && item.getDestination().equalsIgnoreCase(
                        destination.trim())) {
            score += 2;
        }

        return score;
    }

    private record ScoredKnowledge(
            TravelKnowledge knowledge,
            int score) {
    }
}
