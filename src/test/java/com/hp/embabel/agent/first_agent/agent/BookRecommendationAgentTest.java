package com.hp.embabel.agent.first_agent.agent;

import com.embabel.agent.domain.io.UserInput;
import com.embabel.agent.test.unit.FakeOperationContext;
import com.hp.embabel.agent.first_agent.domain.Book;
import com.hp.embabel.agent.first_agent.domain.BookRecommendations;
import com.hp.embabel.agent.first_agent.domain.BookSearchResults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BookRecommendationAgentTest {

    private static final int MINIMUM_YEAR = Year.now().getValue() - 20;

    private BookRecommendationAgent agent;

    @BeforeEach
    void setUp() {
        agent = new BookRecommendationAgent();
    }

    @Test
    void rankTopBooks_filtersOutBooksOlderThanTwentyYears() {
        BookSearchResults searchResults = new BookSearchResults(
                "artificial intelligence",
                List.of(
                        recentBook("Neuromancer", 4.2, 2015),
                        oldBook("The Moon is a Harsh Mistress", 4.6, 1966),
                        recentBook("Klara and the Sun", 4.4, 2021)));

        BookRecommendations recommendations = agent.rankTopBooks(searchResults);

        assertThat(recommendations.topic()).isEqualTo("artificial intelligence");
        assertThat(recommendations.topBooks())
                .extracting(Book::title)
                .containsExactly("Klara and the Sun", "Neuromancer")
                .doesNotContain("The Moon is a Harsh Mistress");
    }

    @Test
    void rankTopBooks_returnsTopFiveBooksSortedByRating() {
        List<Book> candidates = List.of(
                recentBook("Book A", 4.1, MINIMUM_YEAR),
                recentBook("Book B", 4.9, MINIMUM_YEAR + 1),
                recentBook("Book C", 4.5, MINIMUM_YEAR + 2),
                recentBook("Book D", 4.7, MINIMUM_YEAR + 3),
                recentBook("Book E", 4.3, MINIMUM_YEAR + 4),
                recentBook("Book F", 4.8, MINIMUM_YEAR + 5),
                recentBook("Book G", 4.0, MINIMUM_YEAR + 6));

        BookRecommendations recommendations = agent.rankTopBooks(
                new BookSearchResults("machine learning", candidates));

        assertThat(recommendations.topBooks()).hasSize(5);
        assertThat(recommendations.topBooks())
                .extracting(Book::title)
                .containsExactly("Book B", "Book F", "Book D", "Book C", "Book E");
        assertThat(recommendations.topBooks())
                .extracting(Book::averageRating)
                .containsExactly(4.9, 4.8, 4.7, 4.5, 4.3);
    }

    @Test
    void rankTopBooks_returnsFewerThanFiveWhenNotEnoughRecentBooksExist() {
        BookSearchResults searchResults = new BookSearchResults(
                "philosophy",
                List.of(
                        recentBook("Recent One", 4.6, MINIMUM_YEAR + 1),
                        oldBook("Ancient One", 4.9, 1980),
                        recentBook("Recent Two", 4.2, MINIMUM_YEAR + 2)));

        BookRecommendations recommendations = agent.rankTopBooks(searchResults);

        assertThat(recommendations.topBooks()).hasSize(2);
        assertThat(recommendations.topBooks())
                .extracting(Book::title)
                .containsExactly("Recent One", "Recent Two");
    }

    @Test
    void rankTopBooks_returnsEmptyListWhenAllBooksAreTooOld() {
        BookSearchResults searchResults = new BookSearchResults(
                "classic literature",
                List.of(
                        oldBook("Pride and Prejudice", 4.8, 1813),
                        oldBook("1984", 4.7, 1949)));

        BookRecommendations recommendations = agent.rankTopBooks(searchResults);

        assertThat(recommendations.topBooks()).isEmpty();
    }

    @Test
    void searchBooks_usesFakeLlmAndReturnsStructuredResults() {
        FakeOperationContext context = FakeOperationContext.create();
        BookSearchResults expectedResults = new BookSearchResults(
                "science fiction",
                List.of(
                        recentBook("Project Hail Mary", 4.5, 2021),
                        recentBook("The Three-Body Problem", 4.3, 2014)));
        context.expectResponse(expectedResults);

        UserInput userInput = new UserInput("best science fiction books");

        BookSearchResults actualResults = agent.searchBooks(userInput, context);

        assertThat(actualResults).isEqualTo(expectedResults);
        assertThat(context.getLlmInvocations()).hasSize(1);
        assertThat(context.getLlmInvocations().getFirst().getPrompt())
                .contains("best science fiction books");
        assertThat(context.getLlmInvocations().getFirst().getPrompt())
                .contains(String.valueOf(MINIMUM_YEAR));
    }

    private static Book recentBook(String title, double rating, int publicationYear) {
        return new Book(title, "Test Author", publicationYear, rating, "Highly praised by readers.");
    }

    private static Book oldBook(String title, double rating, int publicationYear) {
        return new Book(title, "Classic Author", publicationYear, rating, "A timeless classic.");
    }
}