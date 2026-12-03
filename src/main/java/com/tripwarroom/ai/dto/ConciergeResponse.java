package com.tripwarroom.ai.dto;

import java.util.List;

public class ConciergeResponse {

    private String answer;
    private List<KnowledgeResult> sources;

    public ConciergeResponse(
            String answer,
            List<KnowledgeResult> sources) {

        this.answer = answer;
        this.sources = sources;
    }

    public String getAnswer() {
        return answer;
    }

    public List<KnowledgeResult> getSources() {
        return sources;
    }

    public static class KnowledgeResult {

        private String title;
        private String destination;
        private String category;
        private String content;

        public KnowledgeResult(
                String title,
                String destination,
                String category,
                String content) {

            this.title = title;
            this.destination = destination;
            this.category = category;
            this.content = content;
        }

        public String getTitle() {
            return title;
        }

        public String getDestination() {
            return destination;
        }

        public String getCategory() {
            return category;
        }

        public String getContent() {
            return content;
        }
    }
}
