package com.hp.embabel.agent.first_agent.agent;

import com.embabel.agent.api.annotation.AchievesGoal;
import com.embabel.agent.api.annotation.Action;
import com.embabel.agent.api.annotation.Agent;
import com.embabel.agent.api.common.OperationContext;
import com.embabel.agent.core.CoreToolGroups;
import com.embabel.agent.domain.io.UserInput;
import com.hp.embabel.agent.first_agent.domain.Book;
import com.hp.embabel.agent.first_agent.domain.BookRecommendations;
import com.hp.embabel.agent.first_agent.domain.BookSearchResults;

import java.time.Year;
import java.util.Comparator;
import java.util.List;

@Agent(description = "Recommends the 5 best books for a topic based on reviews and recency")
public class BookRecommendationAgent {

    private static final int MAX_AGE_YEARS = 20;
    private static final int TOP_BOOK_COUNT = 5;

    @Action
    public BookSearchResults searchBooks(UserInput userInput, OperationContext context) {
        int minimumYear = Year.now().getValue() - MAX_AGE_YEARS;

        return context.ai()
                .withLlmByRole("researcher")
                .withToolGroup(CoreToolGroups.WEB)
                .createObject("""
                        You are a literary research assistant.
                        Find highly reviewed books matching this request: %s

                        Search for real books with strong reader and critic reviews.
                        Return at least 10 candidate books including:
                        - title
                        - author
                        - publicationYear (4-digit year)
                        - averageRating (0.0 to 5.0 based on aggregated review scores)
                        - reviewSummary (one sentence on why readers praise it)

                        Prefer books published in %d or later, but include a few older titles
                        so they can be filtered downstream.
                        """.formatted(userInput.getContent(), minimumYear),
                        BookSearchResults.class);
    }

    @AchievesGoal(description = "Return the 5 best recent books ranked by review score based upon topic")
    @Action
    public BookRecommendations rankTopBooks(BookSearchResults searchResults) {
        int minimumYear = Year.now().getValue() - MAX_AGE_YEARS;

        List<Book> topBooks = searchResults.candidates().stream()
                .filter(book -> book.publicationYear() >= minimumYear)
                .sorted(Comparator.comparingDouble(Book::averageRating).reversed())
                .limit(TOP_BOOK_COUNT)
                .toList();

        return new BookRecommendations(searchResults.topic(), topBooks);
    }
}