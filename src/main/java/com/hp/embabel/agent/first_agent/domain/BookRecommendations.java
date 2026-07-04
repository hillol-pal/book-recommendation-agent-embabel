package com.hp.embabel.agent.first_agent.domain;

import java.util.List;

public record BookRecommendations(String topic, List<Book> topBooks) {
}