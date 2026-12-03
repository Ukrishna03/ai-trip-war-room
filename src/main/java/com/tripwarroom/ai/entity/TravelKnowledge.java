package com.tripwarroom.ai.entity;

public class TravelKnowledge {

    private String id;
    private String destination;
    private String title;
    private String category;
    private String content;
    private String tags;

    public TravelKnowledge(
            String id,
            String destination,
            String title,
            String category,
            String content,
            String tags) {

        this.id = id;
        this.destination = destination;
        this.title = title;
        this.category = category;
        this.content = content;
        this.tags = tags;
    }

    public String getId() {
        return id;
    }

    public String getDestination() {
        return destination;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public String getContent() {
        return content;
    }

    public String getTags() {
        return tags;
    }
}
