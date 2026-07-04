package com.hp.embabel.agent.first_agent.domain;

import java.util.List;

public record BookSearchResults(String topic, List<Book> candidates) {
}