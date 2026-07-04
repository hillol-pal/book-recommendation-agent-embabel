package com.hp.embabel.agent.first_agent.domain;

public record Book(
        String title,
        String author,
        int publicationYear,
        double averageRating,
        String reviewSummary) {
}