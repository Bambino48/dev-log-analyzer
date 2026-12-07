
package io.github.bambino48.devloganalyzer.domain.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Match summary domain contract")
class MatchSummaryTest {

    @Test
    @DisplayName("Should preserve valid match counters")
    void shouldPreserveValidMatchCounters() {

        MatchSummary summary = new MatchSummary(2500L, 1000L);

        assertAll(() -> assertEquals(2500L, summary.totalMatches()),
                () -> assertEquals(1000L, summary.displayedMatches()));
    }

    @Test
    @DisplayName("Should accept an empty matching result")
    void shouldAcceptEmptyMatchingResult() {

        MatchSummary summary = new MatchSummary(0L, 0L);

        assertAll(() -> assertEquals(0L, summary.totalMatches()), () -> assertEquals(0L, summary.displayedMatches()),
                () -> assertEquals(0L, summary.omittedMatches()), () -> assertFalse(summary.outputTruncated()));
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 1000L, 2500L})
    @DisplayName("Should report no truncation when all matches are displayed")
    void shouldReportNoTruncationWhenAllMatchesAreDisplayed(long totalMatches) {

        MatchSummary summary = new MatchSummary(totalMatches, totalMatches);

        assertAll(() -> assertFalse(summary.outputTruncated()), () -> assertEquals(0L, summary.omittedMatches()));
    }

    @ParameterizedTest
    @CsvSource({"2, 1, 1", "1001, 1000, 1", "2500, 1000, 1500"})
    @DisplayName("Should report truncation and the exact omitted match count")
    void shouldReportTruncationAndOmittedMatches(long totalMatches, long displayedMatches,
            long expectedOmittedMatches) {

        MatchSummary summary = new MatchSummary(totalMatches, displayedMatches);

        assertAll(() -> assertTrue(summary.outputTruncated()),
                () -> assertEquals(expectedOmittedMatches, summary.omittedMatches()));
    }

    @Test
    @DisplayName("Should support matching results with no displayed entries")
    void shouldSupportMatchingResultsWithNoDisplayedEntries() {

        MatchSummary summary = new MatchSummary(25L, 0L);

        assertAll(() -> assertEquals(25L, summary.totalMatches()), () -> assertEquals(0L, summary.displayedMatches()),
                () -> assertEquals(25L, summary.omittedMatches()), () -> assertTrue(summary.outputTruncated()));
    }

    @ParameterizedTest
    @ValueSource(longs = {-1L, Long.MIN_VALUE})
    @DisplayName("Should reject negative total matches")
    void shouldRejectNegativeTotalMatches(long totalMatches) {

        assertThrows(IllegalArgumentException.class, () -> new MatchSummary(totalMatches, 0L));
    }

    @ParameterizedTest
    @ValueSource(longs = {-1L, Long.MIN_VALUE})
    @DisplayName("Should reject negative displayed matches")
    void shouldRejectNegativeDisplayedMatches(long displayedMatches) {

        assertThrows(IllegalArgumentException.class, () -> new MatchSummary(10L, displayedMatches));
    }

    @ParameterizedTest
    @CsvSource({"0, 1", "10, 11", "9223372036854775806, 9223372036854775807"})
    @DisplayName("Should reject displayed matches exceeding total matches")
    void shouldRejectDisplayedMatchesExceedingTotal(long totalMatches, long displayedMatches) {

        assertThrows(IllegalArgumentException.class, () -> new MatchSummary(totalMatches, displayedMatches));
    }

    @Test
    @DisplayName("Should accept maximum counters without truncation")
    void shouldAcceptMaximumCountersWithoutTruncation() {

        MatchSummary summary = new MatchSummary(Long.MAX_VALUE, Long.MAX_VALUE);

        assertAll(() -> assertEquals(Long.MAX_VALUE, summary.totalMatches()),
                () -> assertEquals(Long.MAX_VALUE, summary.displayedMatches()),
                () -> assertEquals(0L, summary.omittedMatches()), () -> assertFalse(summary.outputTruncated()));
    }

    @Test
    @DisplayName("Should calculate maximum omitted matches safely")
    void shouldCalculateMaximumOmittedMatchesSafely() {

        MatchSummary summary = new MatchSummary(Long.MAX_VALUE, 0L);

        assertAll(() -> assertEquals(Long.MAX_VALUE, summary.omittedMatches()),
                () -> assertTrue(summary.outputTruncated()));
    }
}
